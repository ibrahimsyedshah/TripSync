import React from "react";
import { useAuth } from "../AuthContext";

export default function Dashboard() {
  const { user } = useAuth();
  console.log(user.username)
  return <h1>Welcome {user?.username}</h1>;
}