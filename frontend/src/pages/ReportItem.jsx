import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api, imageSrc } from '../api/client';
import Spinner from '../components/Spinner';
import { CAMPUS_LOCATIONS, CATEGORIES, todayIso } from '../constants';

const EMPTY = { title: '', description: '', category: '', location: '', eventDate: todayIso(), imageUrl: '' };

/**
 * One form for three cases:
 *   /report/lost      -> new LOST report
 *   /report/found     -> new FOUND report
 *   /items/:id/edit   -> edit an existing report
 */
export default function ReportItem() {
  const { kind, id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();

  const [type, setType] = useState(kind === 'found' ? 'FOUND' : 'LOST');
  const [form, setForm] = useState(EMPTY);
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState('');
  const [loading, setLoading] = useState(isEdit);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  // New report: reset when switching between /report/lost and /report/found
  useEffect(() => {
    if (!isEdit) {
      setType(kind === 'found' ? 'FOUND' : 'LOST');
      setForm(EMPTY);
      setFile(null);
      setPreview('');
    }
  }, [kind, isEdit]);

  // Edit: load the existing item into the form
  useEffect(() => {
    if (!isEdit) return;
    api
      .getItem(id)
      .then((item) => {
        setType(item.type);
        setForm({
          title: item.title,
          description: item.description,
          category: item.category,
          location: item.location,
          eventDate: item.eventDate,
          imageUrl: item.imageUrl ?? '',
        });
        setPreview(imageSrc(item.imageUrl) ?? '');
      })
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  function update(field, value) {
    setForm((current) => ({ ...current, [field]: value }));
  }

  function handleFile(event) {
    const chosen = event.target.files[0];
    if (!chosen) return;
    if (chosen.size > 5 * 1024 * 1024) {
      setError('Image is too large (maximum 5 MB).');
      return;
    }
    setError('');
    setFile(chosen);
    setPreview(URL.createObjectURL(chosen));
  }

  function removeImage() {
    setFile(null);
    setPreview('');
    update('imageUrl', '');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setError('');
    try {
      // 1) upload the photo first (if a new one was chosen) -> we get its URL back
      let imageUrl = form.imageUrl;
      if (file) {
        const upload = await api.uploadImage(file);
        imageUrl = upload.url;
      }
      // 2) send the report as JSON
      const payload = { ...form, type, imageUrl: imageUrl || null };
      const saved = isEdit ? await api.updateItem(id, payload) : await api.createItem(payload);
      const flash = isEdit
        ? 'Changes saved.'
        : saved.verified
          ? 'Report published.'
          : 'Thank you! Your report was submitted and will be public after an admin verifies it.';
      navigate(`/items/${saved.id}`, { state: { flash } });
    } catch (e) {
      setError(e.message);
      setSaving(false);
    }
  }

  if (loading) return <Spinner />;

  const isLost = type === 'LOST';
  return (
    <section className="container section narrow">
      <h1>{isEdit ? 'Edit report' : isLost ? 'Report a lost item' : 'Report a found item'}</h1>
      <p className="muted">
        {isLost
          ? 'Describe your item as precisely as you can — colour, brand, stickers, what was inside.'
          : 'Thank you for helping! Describe what you found and where you left it (e.g. handed to reception).'}
      </p>

      {isEdit && (
        <div className="segmented segmented--form">
          {['LOST', 'FOUND'].map((value) => (
            <button type="button" key={value} className={type === value ? 'is-active' : ''} onClick={() => setType(value)}>
              {value === 'LOST' ? 'Lost' : 'Found'}
            </button>
          ))}
        </div>
      )}

      {error && <p className="alert alert--error">{error}</p>}

      <form className={`card form form--${type.toLowerCase()}`} onSubmit={handleSubmit}>
        <label className="field">
          <span>Title *</span>
          <input required maxLength={120} value={form.title} onChange={(e) => update('title', e.target.value)}
            placeholder={isLost ? 'e.g. Black Samsung Galaxy phone' : 'e.g. Samsung phone with blue case'} />
        </label>

        <div className="form__row">
          <label className="field">
            <span>Category *</span>
            <select required value={form.category} onChange={(e) => update('category', e.target.value)}>
              <option value="" disabled>Choose a category</option>
              {CATEGORIES.map((c) => (
                <option key={c.value} value={c.value}>{c.icon} {c.label}</option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>{isLost ? 'Date lost *' : 'Date found *'}</span>
            <input required type="date" max={todayIso()} value={form.eventDate} onChange={(e) => update('eventDate', e.target.value)} />
          </label>
        </div>

        <label className="field">
          <span>{isLost ? 'Where did you lose it? *' : 'Where did you find it? *'}</span>
          <input required maxLength={150} list="campus-locations" value={form.location}
            onChange={(e) => update('location', e.target.value)} placeholder="e.g. Main Library, 2nd floor" />
          <datalist id="campus-locations">
            {CAMPUS_LOCATIONS.map((place) => (
              <option key={place} value={place} />
            ))}
          </datalist>
        </label>

        <label className="field">
          <span>Description *</span>
          <textarea required rows={5} maxLength={1000} value={form.description}
            onChange={(e) => update('description', e.target.value)}
            placeholder="Colour, brand, marks, contents…" />
          <small className="muted">{form.description.length}/1000</small>
        </label>

        <div className="field">
          <span>Photo (optional, max 5 MB)</span>
          {preview ? (
            <div className="upload-preview">
              <img src={preview} alt="Preview" />
              <button type="button" className="btn btn--ghost btn--sm" onClick={removeImage}>Remove photo</button>
            </div>
          ) : (
            <label className="upload-drop">
              <input type="file" accept="image/*" onChange={handleFile} />
              <span>📷 Click to choose a photo</span>
            </label>
          )}
        </div>

        <div className="form__actions">
          <Link to={isEdit ? `/items/${id}` : '/'} className="btn btn--ghost">Cancel</Link>
          <button type="submit" className={`btn ${isLost ? 'btn--lost' : 'btn--found'}`} disabled={saving}>
            {saving ? 'Saving…' : isEdit ? 'Save changes' : 'Submit report'}
          </button>
        </div>
      </form>
    </section>
  );
}
