import { ScheduleForm } from '../components/ScheduleForm';

export default function SchedulePage() {
  return (
    <main className="container">
      <header className="page-header">
        <h1>Driver — Schedule Availability</h1>
        <p className="muted">Select your weekly availability and save.</p>
      </header>
      <ScheduleForm />
    </main>
  );
}
