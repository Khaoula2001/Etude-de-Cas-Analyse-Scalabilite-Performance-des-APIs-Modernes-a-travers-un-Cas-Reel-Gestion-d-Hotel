import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

function App() {
  const [reservations, setReservations] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchReservations();
  }, []);

  const fetchReservations = async () => {
    setLoading(true);
    try {
      const response = await axios.get('http://localhost:8080/api/rest/reservations');
      setReservations(response.data);
    } catch (error) {
      console.error("Error fetching reservations", error);
    }
    setLoading(false);
  };

  return (
    <div className="App">
      <header className="App-header">
        <h1>Hotel Management System</h1>
      </header>
      <main>
        <h2>Reservations (REST)</h2>
        {loading ? <p>Loading...</p> : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Client</th>
                <th>Chambre</th>
                <th>Dates</th>
              </tr>
            </thead>
            <tbody>
              {reservations.map(res => (
                <tr key={res.id}>
                  <td>{res.id}</td>
                  <td>{res.client ? res.client.nom : 'N/A'}</td>
                  <td>{res.chambre ? res.chambre.type : 'N/A'}</td>
                  <td>{res.dateDebut} - {res.dateFin}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </main>
    </div>
  );
}

export default App;
