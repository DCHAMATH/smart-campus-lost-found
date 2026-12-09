import { Link, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Admin from './pages/Admin';
import Browse from './pages/Browse';
import Home from './pages/Home';
import ItemDetail from './pages/ItemDetail';
import Login from './pages/Login';
import MyReports from './pages/MyReports';
import Register from './pages/Register';
import ReportItem from './pages/ReportItem';

/** All pages (routes) of the single-page application. */
export default function App() {
  return (
    <div className="app">
      <Navbar />
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/browse" element={<Browse />} />
          <Route path="/items/:id" element={<ItemDetail />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          {/* pages that need login */}
          <Route path="/report/:kind" element={<ProtectedRoute><ReportItem /></ProtectedRoute>} />
          <Route path="/items/:id/edit" element={<ProtectedRoute><ReportItem /></ProtectedRoute>} />
          <Route path="/my-reports" element={<ProtectedRoute><MyReports /></ProtectedRoute>} />

          {/* admin only */}
          <Route path="/admin" element={<ProtectedRoute adminOnly><Admin /></ProtectedRoute>} />

          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <footer className="footer">
        <div className="container">
          Smart Campus Lost &amp; Found · React + Spring Boot + MySQL · Team project 2026
        </div>
      </footer>
    </div>
  );
}

function NotFound() {
  return (
    <section className="container section center">
      <h1>Page not found</h1>
      <Link to="/" className="link">Go to the home page</Link>
    </section>
  );
}
