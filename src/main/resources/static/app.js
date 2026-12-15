const byId = (id) => document.getElementById(id);
const currency = new Intl.NumberFormat("en-CA", {
  style: "currency",
  currency: "CAD",
});
const transactionsPath = "/api/transactions";
const message = byId("message");

async function api(path, options) {
  const response = await fetch(path, options);
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.error || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

async function deleteTransaction(transactionId, button) {
  button.disabled = true;
  try {
    await api(`${transactionsPath}/${transactionId}`, { method: "DELETE" });
    button.closest("tr").remove();
    await refresh();
    message.textContent = "Transaction deleted.";
  } catch (error) {
    message.textContent = error.message;
  } finally {
    button.disabled = false;
  }
}

function renderTransactions(transactions) {
  const rows = document.createDocumentFragment();
  for (const transaction of transactions) {
    const row = document.createElement("tr");
    const values = [
      transaction.date,
      transaction.description,
      transaction.category,
      transaction.kind,
      currency.format(transaction.amount),
    ];
    for (const value of values) {
      row.insertCell().textContent = value;
    }

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.textContent = "Delete";
    deleteButton.onclick = () =>
      deleteTransaction(transaction.id, deleteButton);
    row.insertCell().append(deleteButton);
    rows.append(row);
  }
  byId("rows").replaceChildren(rows);
}

let latestRefresh = 0;
async function refresh() {
  const refreshId = ++latestRefresh;
  const [transactions, summary] = await Promise.all([
    api(transactionsPath),
    api("/api/summary"),
  ]);
  if (refreshId !== latestRefresh) return;

  for (const key of ["income", "expenses", "balance"]) {
    byId(key).textContent = currency.format(summary[key]);
  }
  renderTransactions(transactions);
}

function setDefaultDate(form) {
  form.elements.date.value = new Date().toISOString().slice(0, 10);
}

const form = byId("form");
const addButton = form.querySelector("button");
setDefaultDate(form);
form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (addButton.disabled) return;

  const transaction = Object.fromEntries(new FormData(form));
  transaction.amount = Number(transaction.amount);
  addButton.disabled = true;
  try {
    await api(transactionsPath, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(transaction),
    });
    form.reset();
    setDefaultDate(form);
    await refresh();
    message.textContent = "Transaction added.";
  } catch (error) {
    message.textContent = error.message;
  } finally {
    addButton.disabled = false;
  }
});

refresh().catch((error) => {
  message.textContent = error.message;
});
