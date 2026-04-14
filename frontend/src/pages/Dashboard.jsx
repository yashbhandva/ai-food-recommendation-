import { useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { Utensils, Clock, Flame, Droplets, AlertTriangle, Lightbulb } from 'lucide-react';

function MealCard({ title, meal, emoji }) {
  if (!meal) return null;
  return (
    <div className="meal-card">
      <div className="meal-card-header">
        <span className="meal-emoji">{emoji}</span>
        <div>
          <h3>{title}</h3>
          <p className="meal-name">{meal.name}</p>
        </div>
      </div>
      <div className="meal-macros">
        <span><Flame size={14} /> {meal.calories} kcal</span>
        <span>🥩 {meal.protein}g protein</span>
        <span>🌾 {meal.carbs}g carbs</span>
        <span>🧈 {meal.fat}g fat</span>
        {meal.preparationTime && <span><Clock size={14} /> {meal.preparationTime}</span>}
      </div>
      {meal.ingredients?.length > 0 && (
        <div className="meal-ingredients">
          <strong>Ingredients:</strong>
          <div className="tag-list">
            {meal.ingredients.map((ing, i) => <span key={i} className="tag">{ing}</span>)}
          </div>
        </div>
      )}
    </div>
  );
}

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(false);

  const fetchRecommendation = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/food/recommend');
      if (res.data?.success) {
        setData(res.data.data);
      } else {
        toast.error(res.data?.message || 'Failed to get recommendations.');
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to get recommendations. Make sure your profile is complete.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <Navbar />
      <div className="page-container">
        <div className="page-header">
          <h2>🍽️ Food Recommendations</h2>
          <p>Get AI-powered personalized meal plans based on your health profile.</p>
        </div>

        <div className="recommend-action">
          <button className="btn-primary btn-large" onClick={fetchRecommendation} disabled={loading}>
            {loading ? (
              <><span className="spinner" /> Generating your meal plan...</>
            ) : (
              <><Utensils size={18} /> Get Today's Meal Plan</>
            )}
          </button>
        </div>

        {data && (
          <div className="recommendation-result">
            {data.healthSummary && (
              <div className="health-summary">
                <h3>Health Summary</h3>
                <p>{data.healthSummary}</p>
              </div>
            )}

            <div className="meals-grid">
              <MealCard title="Breakfast" meal={data.breakfast} emoji="🌅" />
              <MealCard title="Lunch" meal={data.lunch} emoji="☀️" />
              <MealCard title="Dinner" meal={data.dinner} emoji="🌙" />
              <MealCard title="Snacks" meal={data.snacks} emoji="🍎" />
            </div>

            <div className="info-grid">
              {data.waterIntakeRecommendation && (
                <div className="info-card">
                  <h3><Droplets size={18} /> Water Intake</h3>
                  <p>{data.waterIntakeRecommendation}</p>
                </div>
              )}

              {data.foodsToAvoid?.length > 0 && (
                <div className="info-card">
                  <h3><AlertTriangle size={18} /> Foods to Avoid</h3>
                  <div className="tag-list">
                    {data.foodsToAvoid.map((f, i) => <span key={i} className="tag tag-danger">{f}</span>)}
                  </div>
                </div>
              )}

              {data.lifestyleTips?.length > 0 && (
                <div className="info-card info-card-full">
                  <h3><Lightbulb size={18} /> Lifestyle Tips</h3>
                  <ul>
                    {data.lifestyleTips.map((tip, i) => <li key={i}>{tip}</li>)}
                  </ul>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </>
  );
}
