import { useState, useEffect } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { Pencil, User, Activity, Leaf, ArrowRight, ArrowLeft, Check } from 'lucide-react';

const ACTIVITY_LEVELS = ['sedentary', 'lightly_active', 'moderately_active', 'very_active', 'extra_active'];
const GOALS = ['weight_loss', 'weight_gain', 'maintain_weight', 'muscle_gain'];
const DIET_TYPES = ['veg', 'non-veg', 'vegan'];

const defaultForm = {
  age: '', sex: '', height: '', weight: '', activityLevel: '',
  goal: '', foodPreference: '', healthConditions: '', allergies: '',
  dietaryRestrictions: '', waterIntake: '', dietType: '',
  sleepDuration: '', region: '', budget: '',
};

const STEPS = [
  { label: 'Basic Info', icon: <User size={15} /> },
  { label: 'Health & Diet', icon: <Leaf size={15} /> },
  { label: 'Lifestyle', icon: <Activity size={15} /> },
];

function ProfileView({ profile, onEdit }) {
  const items = [
    { label: 'Age', value: profile.age },
    { label: 'Sex', value: profile.sex },
    { label: 'Height', value: `${profile.height} cm` },
    { label: 'Weight', value: `${profile.weight} kg` },
    { label: 'Activity Level', value: profile.activityLevel?.replace(/_/g, ' ') },
    { label: 'Goal', value: profile.goal?.replace(/_/g, ' ') },
    { label: 'Diet Type', value: profile.dietType },
    { label: 'Food Preference', value: profile.foodPreference },
    { label: 'Health Conditions', value: profile.healthConditions || '—' },
    { label: 'Allergies', value: profile.allergies || '—' },
    { label: 'Dietary Restrictions', value: profile.dietaryRestrictions || '—' },
    { label: 'Water Intake', value: profile.waterIntake || '—' },
    { label: 'Sleep Duration', value: profile.sleepDuration || '—' },
    { label: 'Region', value: profile.region || '—' },
    { label: 'Budget', value: profile.budget || '—' },
  ];

  return (
    <div className="profile-view">
      <div className="profile-view-header">
        <div className="profile-avatar">
          {profile.user?.username?.charAt(0).toUpperCase()}
        </div>
        <div>
          <h3>{profile.user?.username}</h3>
          <p>{profile.user?.email}</p>
        </div>
        <button className="btn-edit" onClick={onEdit}>
          <Pencil size={15} /> Edit Profile
        </button>
      </div>

      <div className="profile-view-grid">
        {items.map(({ label, value }) => (
          <div key={label} className="profile-view-item">
            <span className="profile-view-label">{label}</span>
            <span className="profile-view-value">{value}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

function StepIndicator({ step }) {
  return (
    <div className="step-indicator">
      {STEPS.map((s, i) => (
        <div key={i} className={`step ${i < step ? 'done' : i === step ? 'active' : ''}`}>
          <div className="step-circle">
            {i < step ? <Check size={14} /> : s.icon}
          </div>
          <span>{s.label}</span>
          {i < STEPS.length - 1 && <div className="step-line" />}
        </div>
      ))}
    </div>
  );
}

export default function Profile() {
  const [form, setForm] = useState(defaultForm);
  const [profile, setProfile] = useState(null);
  const [mode, setMode] = useState('loading'); // loading | view | create | edit
  const [step, setStep] = useState(0);
  const [loading, setLoading] = useState(false);

  const f = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  useEffect(() => {
    api.get('/api/profile')
      .then((res) => {
        if (!res.data?.success) { setMode('create'); return; }
        const d = res.data.data;
        setProfile(d);
        setForm({
          age: d.age, sex: d.sex, height: d.height, weight: d.weight,
          activityLevel: d.activityLevel, goal: d.goal, foodPreference: d.foodPreference,
          healthConditions: d.healthConditions || '', allergies: d.allergies || '',
          dietaryRestrictions: d.dietaryRestrictions || '', waterIntake: d.waterIntake || '',
          dietType: d.dietType, sleepDuration: d.sleepDuration || '',
          region: d.region || '', budget: d.budget || '',
        });
        setMode('view');
      })
      .catch(() => setMode('create'))
  }, []);

  const handleSubmit = async () => {
    setLoading(true);
    try {
      const payload = { ...form, age: Number(form.age), height: Number(form.height), weight: Number(form.weight) };
      if (mode === 'edit') {
        const res = await api.put('/api/profile', payload);
        if (res.data?.success) { setProfile(res.data.data); toast.success('Profile updated!'); setMode('view'); }
        else toast.error(res.data?.message || 'Failed to update profile');
      } else {
        const res = await api.post('/api/profile', payload);
        if (res.data?.success) { setProfile(res.data.data); toast.success('Profile created!'); setMode('view'); }
        else toast.error(res.data?.message || 'Failed to create profile');
      }
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save profile');
    } finally {
      setLoading(false);
    }
  };

  const nextStep = () => {
    if (step === 0 && (!form.age || !form.sex || !form.height || !form.weight)) {
      toast.error('Please fill all required fields'); return;
    }
    if (step === 1 && (!form.activityLevel || !form.goal || !form.dietType || !form.foodPreference)) {
      toast.error('Please fill all required fields'); return;
    }
    setStep(step + 1);
  };

  if (mode === 'loading') return <><Navbar /><div className="page-loader">Loading...</div></>;

  if (mode === 'view') {
    return (
      <>
        <Navbar />
        <div className="page-container">
          <div className="page-header">
            <h2>My Profile</h2>
            <p>Your health profile used for AI food recommendations.</p>
          </div>
          <ProfileView profile={profile} onEdit={() => { setStep(0); setMode('edit'); }} />
        </div>
      </>
    );
  }

  // create or edit — multi-step form
  return (
    <>
      <Navbar />
      <div className="page-container">
        <div className="page-header">
          <h2>{mode === 'edit' ? 'Edit Profile' : 'Create Profile'}</h2>
          <p>Step {step + 1} of {STEPS.length} — {STEPS[step].label}</p>
        </div>

        <StepIndicator step={step} />

        <div className="profile-form">
          {step === 0 && (
            <div className="form-grid">
              <div className="form-group">
                <label>Age *</label>
                <input type="number" value={form.age} onChange={f('age')} required min={1} max={120} placeholder="e.g. 25" />
              </div>
              <div className="form-group">
                <label>Sex *</label>
                <select value={form.sex} onChange={f('sex')} required>
                  <option value="">Select</option>
                  <option value="male">Male</option>
                  <option value="female">Female</option>
                  <option value="other">Other</option>
                </select>
              </div>
              <div className="form-group">
                <label>Height (cm) *</label>
                <input type="number" value={form.height} onChange={f('height')} required min={50} max={300} placeholder="e.g. 170" />
              </div>
              <div className="form-group">
                <label>Weight (kg) *</label>
                <input type="number" value={form.weight} onChange={f('weight')} required min={1} max={500} placeholder="e.g. 65" />
              </div>
              <div className="form-group">
                <label>Region</label>
                <input type="text" value={form.region} onChange={f('region')} placeholder="e.g. South India" />
              </div>
              <div className="form-group">
                <label>Budget</label>
                <input type="text" value={form.budget} onChange={f('budget')} placeholder="e.g. low, medium, high" />
              </div>
            </div>
          )}

          {step === 1 && (
            <div className="form-grid">
              <div className="form-group">
                <label>Activity Level *</label>
                <select value={form.activityLevel} onChange={f('activityLevel')} required>
                  <option value="">Select</option>
                  {ACTIVITY_LEVELS.map((a) => <option key={a} value={a}>{a.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Goal *</label>
                <select value={form.goal} onChange={f('goal')} required>
                  <option value="">Select</option>
                  {GOALS.map((g) => <option key={g} value={g}>{g.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Diet Type *</label>
                <select value={form.dietType} onChange={f('dietType')} required>
                  <option value="">Select</option>
                  {DIET_TYPES.map((d) => <option key={d} value={d}>{d}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label>Food Preference *</label>
                <input type="text" value={form.foodPreference} onChange={f('foodPreference')} placeholder="e.g. Indian, Mediterranean" required />
              </div>
              <div className="form-group">
                <label>Health Conditions</label>
                <input type="text" value={form.healthConditions} onChange={f('healthConditions')} placeholder="e.g. diabetes, hypertension" />
              </div>
              <div className="form-group">
                <label>Allergies</label>
                <input type="text" value={form.allergies} onChange={f('allergies')} placeholder="e.g. nuts, dairy" />
              </div>
            </div>
          )}

          {step === 2 && (
            <div className="form-grid">
              <div className="form-group">
                <label>Dietary Restrictions</label>
                <input type="text" value={form.dietaryRestrictions} onChange={f('dietaryRestrictions')} placeholder="e.g. gluten-free" />
              </div>
              <div className="form-group">
                <label>Water Intake</label>
                <input type="text" value={form.waterIntake} onChange={f('waterIntake')} placeholder="e.g. 2L/day" />
              </div>
              <div className="form-group">
                <label>Sleep Duration</label>
                <input type="text" value={form.sleepDuration} onChange={f('sleepDuration')} placeholder="e.g. 7-8 hours" />
              </div>
            </div>
          )}

          <div className="step-actions">
            {step > 0 && (
              <button type="button" className="btn-secondary" onClick={() => setStep(step - 1)}>
                <ArrowLeft size={16} /> Back
              </button>
            )}
            {mode === 'edit' && step === 0 && (
              <button type="button" className="btn-secondary" onClick={() => setMode('view')}>
                Cancel
              </button>
            )}
            {step < STEPS.length - 1 ? (
              <button type="button" className="btn-primary" onClick={nextStep}>
                Next <ArrowRight size={16} />
              </button>
            ) : (
              <button type="button" className="btn-primary" onClick={handleSubmit} disabled={loading}>
                {loading ? 'Saving...' : <><Check size={16} /> {mode === 'edit' ? 'Save Changes' : 'Create Profile'}</>}
              </button>
            )}
          </div>
        </div>
      </div>
    </>
  );
}
