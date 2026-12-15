const API_BASE_URL = "http://localhost:8080/api";

// Helper to extract clear field-level validation messages from Spring Boot responses
function getErrorMessage(data, fallbackMessage) {
  if (!data) return fallbackMessage;

  // Check for field-level validation errors first (e.g. { message: "Validation Failed", errors: { password: "..." } })
  const fieldErrors = data.errors || data.fieldErrors || data.details;
  if (fieldErrors && typeof fieldErrors === "object") {
    const messages = Object.entries(fieldErrors).map(
      ([field, msg]) => `${field}: ${msg}`,
    );
    if (messages.length > 0) {
      return messages.join(" | ");
    }
  }

  if (data.message) return data.message;
  if (data.error) return data.error;
  return fallbackMessage;
}

// Authentication API calls
export async function registerUser(userData) {
  const response = await fetch(`${API_BASE_URL}/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(userData),
  });
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(getErrorMessage(data, "Registration failed."));
  }
  return data;
}

export async function loginUser(credentials) {
  const response = await fetch(`${API_BASE_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(credentials),
  });
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(getErrorMessage(data, "Invalid email or password."));
  }
  return data;
}

// Garden inventory API calls
export async function fetchGardenItems(userId) {
  const response = await fetch(`${API_BASE_URL}/users/${userId}/items`);
  if (!response.ok) {
    throw new Error("Failed to load garden items.");
  }
  return response.json();
}

export async function createGardenItem(userId, itemData) {
  const response = await fetch(`${API_BASE_URL}/users/${userId}/items`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(itemData),
  });
  if (!response.ok) {
    throw new Error("Failed to create garden item.");
  }
  return response.json();
}

export async function updateGardenItem(userId, itemId, itemData) {
  const response = await fetch(
    `${API_BASE_URL}/users/${userId}/items/${itemId}`,
    {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(itemData),
    },
  );
  if (!response.ok) {
    throw new Error("Failed to update garden item.");
  }
  return response.json();
}

export async function deleteGardenItem(userId, itemId) {
  const response = await fetch(
    `${API_BASE_URL}/users/${userId}/items/${itemId}`,
    {
      method: "DELETE",
    },
  );
  if (!response.ok) {
    throw new Error("Failed to delete garden item.");
  }
}

// Care planner tasks API calls
export async function fetchCareTasks(userId) {
  const response = await fetch(`${API_BASE_URL}/users/${userId}/tasks`);
  if (!response.ok) {
    throw new Error("Failed to load care tasks.");
  }
  return response.json();
}

export async function createCareTask(userId, taskData) {
  const response = await fetch(`${API_BASE_URL}/users/${userId}/tasks`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(taskData),
  });
  if (!response.ok) {
    throw new Error("Failed to create care task.");
  }
  return response.json();
}

export async function updateCareTask(userId, taskId, taskData) {
  const response = await fetch(
    `${API_BASE_URL}/users/${userId}/tasks/${taskId}`,
    {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(taskData),
    },
  );
  if (!response.ok) {
    throw new Error("Failed to update care task.");
  }
  return response.json();
}

export async function completeCareTask(userId, taskId) {
  const response = await fetch(
    `${API_BASE_URL}/users/${userId}/tasks/${taskId}/complete`,
    { method: "PATCH" },
  );
  if (!response.ok) {
    throw new Error("Failed to mark task as completed.");
  }
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

export async function deleteCareTask(userId, taskId) {
  const response = await fetch(
    `${API_BASE_URL}/users/${userId}/tasks/${taskId}`,
    {
      method: "DELETE",
    },
  );
  if (!response.ok) {
    throw new Error("Failed to delete care task.");
  }
}
// Weather API call
export async function fetchWeather(location = "") {
  const cleaned = location.trim();
  const query = cleaned ? `?location=${cleaned.replace(/\s+/g, "%20")}` : "";
  const response = await fetch(`${API_BASE_URL}/weather${query}`);
  if (!response.ok) {
    throw new Error("Failed to load weather data.");
  }
  return response.json();
}
