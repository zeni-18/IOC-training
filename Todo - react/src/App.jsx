import { useState } from 'react'

function App() {
  const [todos, setTodos] = useState([])
  const [input, setInput] = useState('')

  const handleAdd = (e) => {
    e?.preventDefault()
    if (!input.trim()) return
    const newTodo = {
      id: Date.now(),
      text: input.trim(),
      completed: false,
    }
    setTodos([...todos, newTodo])
    setInput('')
  }

  const handleToggleComplete = (id) => {
    setTodos(
      todos.map((todo) =>
        todo.id === id ? { ...todo, completed: !todo.completed } : todo
      )
    )
  }

  const handleDelete = (id) => {
    setTodos(todos.filter((todo) => todo.id !== id))
  }

  const handleClearAll = () => {
    setTodos([])
  }

  const totalTasks = todos.length
  const completedTasks = todos.filter((t) => t.completed).length
  const pendingTasks = totalTasks - completedTasks

  return (
    <div>
      <h1>To Do App</h1>
      <h3>Total Task :{totalTasks}</h3>
      <h3>Total Completed Task: {completedTasks}</h3>
      <h3>Total Pending Task: {pendingTasks}</h3>
      <hr />
      <form onSubmit={handleAdd} style={{ display: 'inline' }}>
        <input
          type="text"
          placeholder="enter a search"
          value={input}
          onChange={(e) => setInput(e.target.value)}
        />
        <button type="submit">Add</button>
      </form>{' '}
      <button type="button" onClick={handleClearAll}>
        Clear All
      </button>

      <div style={{ marginTop: '16px' }}>
        {todos.map((todo) => (
          <div key={todo.id} style={{ marginBottom: '8px' }}>
            <span
              style={{
                textDecoration: todo.completed ? 'line-through' : 'none',
                marginRight: '8px',
              }}
            >
              {todo.text}
            </span>
            <button onClick={() => handleToggleComplete(todo.id)}>
              Complete
            </button>{' '}
            <button onClick={() => handleDelete(todo.id)}>Delete</button>
          </div>
        ))}
      </div>
    </div>
  )
}

export default App
