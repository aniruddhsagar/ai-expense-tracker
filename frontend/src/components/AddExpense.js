import React, { useState } from "react";
import api from "../api/axios";

export default function AddExpense({ onAdded }) {
  const [description, setDescription] = useState("");
  const [amount, setAmount] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      // The backend calls the AI service to auto-assign a category from this description
      await api.post("/expenses", { description, amount: parseFloat(amount) });
      setDescription("");
      setAmount("");
      onAdded();
    } catch (err) {
      setError(err.response?.data?.error || "Could not add expense");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="bg-white shadow rounded-lg p-6 mb-6">
      <h2 className="text-lg font-semibold mb-3">Add an expense</h2>
      {error && <p className="text-red-500 text-sm mb-2">{error}</p>}
      <div className="flex flex-col sm:flex-row gap-3">
        <input
          type="text"
          placeholder='e.g. "Paid 450 for groceries at DMart"'
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          className="flex-1 border rounded px-3 py-2"
          required
        />
        <input
          type="number"
          step="0.01"
          placeholder="Amount"
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
          className="w-32 border rounded px-3 py-2"
          required
        />
        <button
          type="submit"
          disabled={loading}
          className="bg-indigo-600 text-white rounded px-4 py-2 font-medium hover:bg-indigo-700 disabled:opacity-50"
        >
          {loading ? "Categorizing..." : "Add"}
        </button>
      </div>
      <p className="text-xs text-gray-400 mt-2">
        AI will automatically detect the spending category from your description.
      </p>
    </form>
  );
}
