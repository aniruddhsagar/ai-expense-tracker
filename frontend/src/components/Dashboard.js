import React, { useEffect, useState, useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from "recharts";
import api from "../api/axios";
import AddExpense from "./AddExpense";

const COLORS = ["#6366F1", "#F59E0B", "#10B981", "#EF4444", "#8B5CF6", "#06B6D4", "#6B7280"];

export default function Dashboard() {
  const [expenses, setExpenses] = useState([]);
  const [summary, setSummary] = useState({});
  const navigate = useNavigate();
  const fullName = localStorage.getItem("fullName");

  const loadData = useCallback(async () => {
    const [expensesRes, summaryRes] = await Promise.all([
      api.get("/expenses"),
      api.get("/expenses/summary"),
    ]);
    setExpenses(expensesRes.data);
    setSummary(summaryRes.data);
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleDelete = async (id) => {
    await api.delete(`/expenses/${id}`);
    loadData();
  };

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  const chartData = Object.entries(summary).map(([category, total]) => ({
    name: category,
    value: total,
  }));

  const totalSpent = chartData.reduce((sum, item) => sum + Number(item.value), 0);

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-4xl mx-auto">
        <div className="flex justify-between items-center mb-6">
          <h1 className="text-2xl font-bold text-gray-800">Hi, {fullName || "there"} 👋</h1>
          <button onClick={handleLogout} className="text-sm text-gray-500 hover:text-gray-800">
            Log out
          </button>
        </div>

        <AddExpense onAdded={loadData} />

        <div className="grid md:grid-cols-2 gap-6">
          <div className="bg-white shadow rounded-lg p-6">
            <h2 className="text-lg font-semibold mb-3">Spending by category</h2>
            {chartData.length === 0 ? (
              <p className="text-gray-400 text-sm">No expenses yet — add one above.</p>
            ) : (
              <>
                <ResponsiveContainer width="100%" height={220}>
                  <PieChart>
                    <Pie data={chartData} dataKey="value" nameKey="name" outerRadius={80}>
                      {chartData.map((_, index) => (
                        <Cell key={index} fill={COLORS[index % COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
                <p className="text-sm text-gray-500 mt-2">Total spent: ₹{totalSpent.toFixed(2)}</p>
              </>
            )}
          </div>

          <div className="bg-white shadow rounded-lg p-6">
            <h2 className="text-lg font-semibold mb-3">Recent expenses</h2>
            <ul className="divide-y">
              {expenses.length === 0 && <p className="text-gray-400 text-sm">Nothing here yet.</p>}
              {expenses.map((exp) => (
                <li key={exp.id} className="py-2 flex justify-between items-center">
                  <div>
                    <p className="text-sm font-medium text-gray-800">{exp.description}</p>
                    <span className="text-xs text-gray-400">{exp.category} · {exp.date}</span>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="text-sm font-semibold">₹{Number(exp.amount).toFixed(2)}</span>
                    <button onClick={() => handleDelete(exp.id)} className="text-xs text-red-400 hover:text-red-600">
                      Delete
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
