import { useFirestoreContext } from '../context/FirestoreContext';

export function FloorTabs() {
  const { floors, selectedFloorId, setSelectedFloorId } = useFirestoreContext();

  return (
    <div className="tabs">
      {floors.map((floor) => (
        <button
          key={floor.id}
          className="tab"
          onClick={() => setSelectedFloorId(floor.id)}
          aria-pressed={floor.id === selectedFloorId}
        >
          {floor.name}
        </button>
      ))}
    </div>
  );
}
