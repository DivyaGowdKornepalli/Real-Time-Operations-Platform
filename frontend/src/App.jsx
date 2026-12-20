
import { useEffect, useState } from 'react'

function App() {
  const [devices, setDevices] = useState([])
  const [incidents, setIncidents] = useState([])
  const [events, setEvents] = useState([])
  const [rules, setRules] = useState([])

  const [rule, setRule] = useState({
    ruleName: '',
    ruleType: 'THRESHOLD',
    eventType: 'TEMPERATURE',
    conditionField: 'temperature',
    operator: 'GREATER_THAN',
    thresholdValue: '',
    durationSeconds: '',
    severity: 'HIGH',
    enabled: true,
  })

  // Get all devices
  const getDevices = () => {
    fetch('http://localhost:8080/api/devices')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to fetch devices')
        }
        return response.json()
      })
      .then((data) => {
        console.log('Devices received:', data)
        setDevices(data)
      })
      .catch((error) => console.log('Device Error:', error))
  }

  // Get all incidents
  const getIncidents = () => {
    fetch('http://localhost:8080/api/incidents')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to fetch incidents')
        }
        return response.json()
      })
      .then((data) => {
        console.log('Incidents received:', data)
        setIncidents(data)
      })
      .catch((error) => console.log('Incident Error:', error))
  }

  // Get all events
  const getEvents = () => {
    fetch('http://localhost:8080/api/events')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to fetch events: ' + response.status)
        }
        return response.json()
      })
      .then((data) => {
        console.log('Events received:', data)
        setEvents(data)
      })
      .catch((error) => console.log('Event Error:', error))
  }

  // Get all alert rules
  const getRules = () => {
    fetch('http://localhost:8080/api/rules')
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to fetch rules')
        }
        return response.json()
      })
      .then((data) => {
        console.log('Rules received:', data)
        setRules(data)
      })
      .catch((error) => console.log('Rule Error:', error))
  }

  // Acknowledge incident
  const acknowledgeIncident = (id) => {
    fetch(`http://localhost:8080/api/incidents/${id}/acknowledge`, {
      method: 'PUT',
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to acknowledge incident')
        }
        getIncidents()
      })
      .catch((error) => console.log('Error:', error))
  }

  // Resolve incident
  const resolveIncident = (id) => {
    fetch(`http://localhost:8080/api/incidents/${id}/resolve`, {
      method: 'PUT',
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to resolve incident')
        }
        getIncidents()
      })
      .catch((error) => console.log('Error:', error))
  }

  // Handle rule form changes
  const handleRuleChange = (event) => {
    const { name, value } = event.target

    setRule({
      ...rule,
      [name]: value,
    })
  }

  // Create alert rule
  const createRule = (event) => {
    event.preventDefault()

    const ruleData = {
      ...rule,
      thresholdValue:
        rule.ruleType === 'THRESHOLD'
          ? Number(rule.thresholdValue)
          : null,
      durationSeconds:
        rule.ruleType === 'DEVICE_OFFLINE'
          ? Number(rule.durationSeconds)
          : null,
    }

    fetch('http://localhost:8080/api/rules', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(ruleData),
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error('Unable to create alert rule')
        }
        return response.json()
      })
      .then(() => {
        alert('Alert rule created successfully!')

        setRule({
          ruleName: '',
          ruleType: 'THRESHOLD',
          eventType: 'TEMPERATURE',
          conditionField: 'temperature',
          operator: 'GREATER_THAN',
          thresholdValue: '',
          durationSeconds: '',
          severity: 'HIGH',
          enabled: true,
        })

        getRules()
      })
      .catch((error) => {
        console.log('Error:', error)
        alert(error.message)
      })
  }

  // Load and refresh dashboard every 5 seconds
  useEffect(() => {
    getDevices()
    getIncidents()
    getEvents()
    getRules()

    const interval = setInterval(() => {
      getDevices()
      getIncidents()
      getEvents()
      getRules()
    }, 5000)

    return () => clearInterval(interval)
  }, [])

  // Statistics
  const onlineDevices = devices.filter(
    (device) => device.status === 'ONLINE'
  ).length

  const offlineDevices = devices.filter(
    (device) => device.status === 'OFFLINE'
  ).length

  const openIncidents = incidents.filter(
    (incident) => incident.status === 'OPEN'
  ).length

  return (
    <div className="min-h-screen bg-slate-100">

      {/* Navbar */}
      <nav className="bg-slate-900 text-white px-8 py-5 flex justify-between">
        <h1 className="text-xl font-bold">
          Operations Platform
        </h1>

        <span className="text-green-400">
          ● Backend Connected
        </span>
      </nav>

      <div className="p-8">

        <h2 className="text-2xl font-bold text-slate-800 mb-6">
          Dashboard Overview
        </h2>

        {/* Statistics */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">

          <div className="bg-white p-6 rounded-xl shadow">
            <p className="text-slate-500">Total Devices</p>
            <h3 className="text-3xl font-bold mt-2">
              {devices.length}
            </h3>
          </div>

          <div className="bg-white p-6 rounded-xl shadow">
            <p className="text-slate-500">Online Devices</p>
            <h3 className="text-3xl font-bold text-green-600 mt-2">
              {onlineDevices}
            </h3>
          </div>

          <div className="bg-white p-6 rounded-xl shadow">
            <p className="text-slate-500">Offline Devices</p>
            <h3 className="text-3xl font-bold text-red-600 mt-2">
              {offlineDevices}
            </h3>
          </div>

          <div className="bg-white p-6 rounded-xl shadow">
            <p className="text-slate-500">Open Incidents</p>
            <h3 className="text-3xl font-bold text-orange-500 mt-2">
              {openIncidents}
            </h3>
          </div>

        </div>

        {/* Device Monitoring */}
        <div className="bg-white p-6 rounded-xl shadow mt-8">
          <h2 className="text-xl font-bold mb-4">
            Device Monitoring
          </h2>

          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Device ID</th>
                  <th className="p-3">Device Name</th>
                  <th className="p-3">Location</th>
                  <th className="p-3">Status</th>
                </tr>
              </thead>

              <tbody>
                {devices.map((device) => (
                  <tr key={device.id} className="border-b">
                    <td className="p-3">{device.deviceId}</td>
                    <td className="p-3">{device.deviceName}</td>
                    <td className="p-3">{device.location}</td>
                    <td className="p-3">
                      <span className={
                        device.status === 'ONLINE'
                          ? 'text-green-600 font-semibold'
                          : 'text-red-600 font-semibold'
                      }>
                        {device.status}
                      </span>
                    </td>
                  </tr>
                ))}

                {devices.length === 0 && (
                  <tr>
                    <td colSpan="4" className="p-4 text-center">
                      No devices found
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Live Events */}
        <div className="bg-white p-6 rounded-xl shadow mt-8">
          <h2 className="text-xl font-bold mb-4">
            Live Events
          </h2>

          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Event ID</th>
                  <th className="p-3">Device ID</th>
                  <th className="p-3">Event Type</th>
                  <th className="p-3">Payload</th>
                  <th className="p-3">Processing Status</th>
                  <th className="p-3">Timestamp</th>
                </tr>
              </thead>

              <tbody>
                {events.map((event) => (
                  <tr key={event.id} className="border-b">
                    <td className="p-3">{event.eventId}</td>
                    <td className="p-3">{event.deviceId}</td>
                    <td className="p-3">{event.eventType}</td>
                    <td className="p-3">
                      <pre className="text-sm whitespace-pre-wrap">
                        {event.payload}
                      </pre>
                    </td>
                    <td className="p-3">{event.processingStatus}</td>
                    <td className="p-3">
                      {event.eventTimestamp
                        ? new Date(event.eventTimestamp).toLocaleString()
                        : '-'}
                    </td>
                  </tr>
                ))}

                {events.length === 0 && (
                  <tr>
                    <td colSpan="6" className="p-4 text-center">
                      No events found
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Alert Rules */}
        <div className="bg-white p-6 rounded-xl shadow mt-8">
          <h2 className="text-xl font-bold mb-6">
            Alert Rules Management
          </h2>

          {/* Create Rule Form */}
          <form onSubmit={createRule} className="grid grid-cols-1 md:grid-cols-2 gap-4">

            <div>
              <label className="block mb-2 font-medium">
                Rule Name
              </label>
              <input
                type="text"
                name="ruleName"
                value={rule.ruleName}
                onChange={handleRuleChange}
                placeholder="Enter rule name"
                className="w-full border rounded-lg p-3"
                required
              />
            </div>

            <div>
              <label className="block mb-2 font-medium">
                Rule Type
              </label>
              <select
                name="ruleType"
                value={rule.ruleType}
                onChange={handleRuleChange}
                className="w-full border rounded-lg p-3"
              >
                <option value="THRESHOLD">THRESHOLD</option>
                <option value="EVENT_TYPE">EVENT_TYPE</option>
                <option value="DEVICE_OFFLINE">DEVICE_OFFLINE</option>
              </select>
            </div>

            {rule.ruleType !== 'DEVICE_OFFLINE' && (
              <div>
                <label className="block mb-2 font-medium">
                  Event Type
                </label>
                <input
                  type="text"
                  name="eventType"
                  value={rule.eventType}
                  onChange={handleRuleChange}
                  placeholder="TEMPERATURE"
                  className="w-full border rounded-lg p-3"
                  required
                />
              </div>
            )}

            {rule.ruleType === 'THRESHOLD' && (
              <>
                <div>
                  <label className="block mb-2 font-medium">
                    Condition Field
                  </label>
                  <input
                    type="text"
                    name="conditionField"
                    value={rule.conditionField}
                    onChange={handleRuleChange}
                    placeholder="temperature"
                    className="w-full border rounded-lg p-3"
                    required
                  />
                </div>

                <div>
                  <label className="block mb-2 font-medium">
                    Operator
                  </label>
                  <select
                    name="operator"
                    value={rule.operator}
                    onChange={handleRuleChange}
                    className="w-full border rounded-lg p-3"
                  >
                    <option value="GREATER_THAN">GREATER_THAN</option>
                    <option value="LESS_THAN">LESS_THAN</option>
                    <option value="EQUALS">EQUALS</option>
                  </select>
                </div>

                <div>
                  <label className="block mb-2 font-medium">
                    Threshold Value
                  </label>
                  <input
                    type="number"
                    name="thresholdValue"
                    value={rule.thresholdValue}
                    onChange={handleRuleChange}
                    placeholder="80"
                    className="w-full border rounded-lg p-3"
                    required
                  />
                </div>
              </>
            )}

            {rule.ruleType === 'DEVICE_OFFLINE' && (
              <div>
                <label className="block mb-2 font-medium">
                  Offline Duration (Seconds)
                </label>
                <input
                  type="number"
                  name="durationSeconds"
                  value={rule.durationSeconds}
                  onChange={handleRuleChange}
                  placeholder="60"
                  className="w-full border rounded-lg p-3"
                  min="1"
                  required
                />
              </div>
            )}

            <div>
              <label className="block mb-2 font-medium">
                Severity
              </label>
              <select
                name="severity"
                value={rule.severity}
                onChange={handleRuleChange}
                className="w-full border rounded-lg p-3"
              >
                <option value="LOW">LOW</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HIGH">HIGH</option>
                <option value="CRITICAL">CRITICAL</option>
              </select>
            </div>

            <div className="flex items-center gap-3">
              <input
                type="checkbox"
                name="enabled"
                checked={rule.enabled}
                onChange={(event) =>
                  setRule({
                    ...rule,
                    enabled: event.target.checked,
                  })
                }
              />
              <label className="font-medium">
                Enable Rule
              </label>
            </div>

            <div className="md:col-span-2">
              <button
                type="submit"
                className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-lg"
              >
                Create Alert Rule
              </button>
            </div>

          </form>

          {/* Existing Rules */}
          <h3 className="text-lg font-bold mt-8 mb-4">
            Existing Alert Rules
          </h3>

          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Rule Name</th>
                  <th className="p-3">Rule Type</th>
                  <th className="p-3">Event Type</th>
                  <th className="p-3">Threshold</th>
                  <th className="p-3">Severity</th>
                  <th className="p-3">Status</th>
                </tr>
              </thead>

              <tbody>
                {rules.map((item) => (
                  <tr key={item.id} className="border-b">
                    <td className="p-3">{item.ruleName}</td>
                    <td className="p-3">{item.ruleType}</td>
                    <td className="p-3">{item.eventType || '-'}</td>
                    <td className="p-3">
                      {item.thresholdValue ?? item.durationSeconds ?? '-'}
                    </td>
                    <td className="p-3">{item.severity}</td>
                    <td className="p-3">
                      <span className={
                        item.enabled
                          ? 'text-green-600 font-semibold'
                          : 'text-red-600 font-semibold'
                      }>
                        {item.enabled ? 'ENABLED' : 'DISABLED'}
                      </span>
                    </td>
                  </tr>
                ))}

                {rules.length === 0 && (
                  <tr>
                    <td colSpan="6" className="p-4 text-center">
                      No alert rules found
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Recent Incidents */}
        <div className="bg-white p-6 rounded-xl shadow mt-8">
          <h2 className="text-xl font-bold mb-4">
            Recent Incidents
          </h2>

          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead className="bg-slate-100">
                <tr>
                  <th className="p-3">Device ID</th>
                  <th className="p-3">Title</th>
                  <th className="p-3">Severity</th>
                  <th className="p-3">Status</th>
                  <th className="p-3">Actions</th>
                </tr>
              </thead>

              <tbody>
                {incidents.map((incident) => (
                  <tr key={incident.id} className="border-b">
                    <td className="p-3">{incident.deviceId}</td>
                    <td className="p-3">{incident.title}</td>
                    <td className="p-3">
                      <span className="font-semibold text-orange-600">
                        {incident.severity}
                      </span>
                    </td>
                    <td className="p-3">
                      <span className={
                        incident.status === 'OPEN'
                          ? 'text-red-600 font-semibold'
                          : incident.status === 'ACKNOWLEDGED'
                            ? 'text-blue-600 font-semibold'
                            : 'text-green-600 font-semibold'
                      }>
                        {incident.status}
                      </span>
                    </td>

                    <td className="p-3 space-x-2">
                      {incident.status === 'OPEN' && (
                        <button
                          onClick={() => acknowledgeIncident(incident.id)}
                          className="bg-blue-600 hover:bg-blue-700 text-white px-3 py-1 rounded"
                        >
                          Acknowledge
                        </button>
                      )}

                      {incident.status !== 'RESOLVED' && (
                        <button
                          onClick={() => resolveIncident(incident.id)}
                          className="bg-green-600 hover:bg-green-700 text-white px-3 py-1 rounded"
                        >
                          Resolve
                        </button>
                      )}
                    </td>
                  </tr>
                ))}

                {incidents.length === 0 && (
                  <tr>
                    <td colSpan="5" className="p-4 text-center">
                      No incidents found
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

      </div>
    </div>
  )
}

export default App
