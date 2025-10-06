import { Navigate } from "react-router-dom";
import { useAuth } from "./AuthContext";

export default function ProtectedRoute({ children }) {
  const { user, ready } = useAuth();

  if (!ready) return null; // or a spinner while we read localStorage
  if (!user) return <Navigate to="/signin" replace />;

  return children;
}