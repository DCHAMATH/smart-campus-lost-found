import { Link } from 'react-router-dom';
import { imageSrc } from '../api/client';
import { categoryIcon, categoryLabel, formatDate } from '../constants';
import { StatusBadge, TypeBadge } from './Badges';

/** One item in a grid (Home, Browse). Clicking it opens the detail page. */
export default function ItemCard({ item }) {
  const image = imageSrc(item.imageUrl);
  return (
    <Link to={`/items/${item.id}`} className="item-card">
      <div className="item-card__image">
        {image ? (
          <img src={image} alt={item.title} loading="lazy" />
        ) : (
          <span className="item-card__placeholder" aria-hidden="true">
            {categoryIcon(item.category)}
          </span>
        )}
        <TypeBadge type={item.type} />
      </div>
      <div className="item-card__body">
        <div className="item-card__meta">
          <span>{categoryLabel(item.category)}</span>
          {item.status !== item.type && <StatusBadge status={item.status} />}
        </div>
        <h3>{item.title}</h3>
        <p className="item-card__line">
          <span aria-hidden="true">📍</span> {item.location}
        </p>
        <p className="item-card__line">
          <span aria-hidden="true">📅</span> {formatDate(item.eventDate)}
        </p>
      </div>
    </Link>
  );
}
