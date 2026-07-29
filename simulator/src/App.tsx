import { LoginScreen } from './components/LoginScreen';
import { FirestoreProvider } from './context/FirestoreContext';
import { FloorTabs } from './components/FloorTabs';
import { DeviceList } from './components/DeviceList';

export default function App() {
  return (
    <LoginScreen>
      <FirestoreProvider>
        <div className="app-shell">
          <header className="topbar">
            <h1>Smart Home Simulator</h1>
            <span className="topbar-subtitle">HARDWARE CONSOLE</span>
          </header>
          <main className="main">
            <FloorTabs />
            <DeviceList />
          </main>
        </div>
      </FirestoreProvider>
    </LoginScreen>
  );
}
