(function () {
  "use strict";

  const state = {
    events: [],
    selectedEvent: null,
    availability: null,
    selectedSeat: null,
    lock: null,
    booking: null,
    payment: null,
    health: {
      event: "unknown",
      booking: "unknown",
      payment: "unknown"
    },
    activity: [],
    userId: loadUserId()
  };

  const elements = {
    healthStrip: document.getElementById("healthStrip"),
    eventList: document.getElementById("eventList"),
    cityFilter: document.getElementById("cityFilter"),
    categoryFilter: document.getElementById("categoryFilter"),
    refreshEventsButton: document.getElementById("refreshEventsButton"),
    eventSummary: document.getElementById("eventSummary"),
    refreshAvailabilityButton: document.getElementById("refreshAvailabilityButton"),
    seatGrid: document.getElementById("seatGrid"),
    userIdInput: document.getElementById("userIdInput"),
    selectedEventText: document.getElementById("selectedEventText"),
    selectedSeatText: document.getElementById("selectedSeatText"),
    selectedPriceText: document.getElementById("selectedPriceText"),
    lockText: document.getElementById("lockText"),
    bookingText: document.getElementById("bookingText"),
    paymentText: document.getElementById("paymentText"),
    lockButton: document.getElementById("lockButton"),
    bookButton: document.getElementById("bookButton"),
    waitlistButton: document.getElementById("waitlistButton"),
    pollBookingButton: document.getElementById("pollBookingButton"),
    checkPaymentButton: document.getElementById("checkPaymentButton"),
    simulatePaymentButton: document.getElementById("simulatePaymentButton"),
    activityLog: document.getElementById("activityLog")
  };

  function loadUserId() {
    const existing = window.localStorage.getItem("ticketing-user-id");
    if (existing) {
      return existing;
    }
    const generated = createId();
    window.localStorage.setItem("ticketing-user-id", generated);
    return generated;
  }

  function createId() {
    if (window.crypto && typeof window.crypto.randomUUID === "function") {
      return window.crypto.randomUUID();
    }
    return "10000000-1000-4000-8000-100000000000".replace(/[018]/g, character =>
      (Number(character) ^ window.crypto.getRandomValues(new Uint8Array(1))[0] & 15 >> Number(character) / 4).toString(16)
    );
  }

  function compact(value) {
    if (!value) {
      return "None";
    }
    const text = String(value);
    return text.length <= 18 ? text : `${text.slice(0, 8)}...${text.slice(-6)}`;
  }

  function dateLabel(value) {
    if (!value) {
      return "TBD";
    }
    try {
      return new Intl.DateTimeFormat(undefined, {
        dateStyle: "medium",
        timeStyle: "short"
      }).format(new Date(value));
    } catch (error) {
      return value;
    }
  }

  function moneyLabel(money) {
    if (!money) {
      return "None";
    }
    const currency = money.currency || "USD";
    const amount = Number(money.amount || 0);
    try {
      return new Intl.NumberFormat(undefined, {
        style: "currency",
        currency,
        maximumFractionDigits: 2
      }).format(amount);
    } catch (error) {
      return `${currency} ${amount.toFixed(2)}`;
    }
  }

  function cssStatus(status) {
    return String(status || "requested").toLowerCase().replace(/_/g, "-");
  }

  function clear(node) {
    while (node.firstChild) {
      node.removeChild(node.firstChild);
    }
  }

  function make(tag, className, text) {
    const node = document.createElement(tag);
    if (className) {
      node.className = className;
    }
    if (text !== undefined) {
      node.textContent = text;
    }
    return node;
  }

  async function api(path, options = {}) {
    const headers = {
      "content-type": "application/json",
      "x-correlation-id": `frontend-${createId()}`
    };
    const init = {
      ...options,
      headers: {
        ...headers,
        ...(options.headers || {})
      }
    };
    if (init.body && typeof init.body !== "string") {
      init.body = JSON.stringify(init.body);
    }
    const response = await fetch(path, init);
    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("application/json") ? await response.json() : await response.text();
    if (!response.ok) {
      const detail = payload && typeof payload === "object"
        ? payload.message || payload.detail || payload.error || JSON.stringify(payload)
        : payload;
      throw new Error(detail || `HTTP ${response.status}`);
    }
    return payload;
  }

  function logActivity(message, level = "info") {
    state.activity.unshift({
      message,
      level,
      at: new Date()
    });
    state.activity = state.activity.slice(0, 10);
    renderActivity();
  }

  function renderActivity() {
    clear(elements.activityLog);
    if (state.activity.length === 0) {
      elements.activityLog.appendChild(make("div", "empty-state", "Ready"));
      return;
    }
    state.activity.forEach(item => {
      const node = make("div", `activity-item ${item.level}`);
      node.appendChild(make("p", "activity-message", item.message));
      node.appendChild(make("span", "activity-time", item.at.toLocaleTimeString()));
      elements.activityLog.appendChild(node);
    });
  }

  async function checkHealth() {
    const services = ["event", "booking", "payment"];
    const results = await Promise.allSettled(services.map(service => api(`/api/health/${service}`)));
    results.forEach((result, index) => {
      const service = services[index];
      state.health[service] = result.status === "fulfilled" && result.value.status === "UP" ? "up" : "down";
    });
    renderHealth();
  }

  function renderHealth() {
    clear(elements.healthStrip);
    ["event", "booking", "payment"].forEach(service => {
      const label = `${service[0].toUpperCase()}${service.slice(1)} ${state.health[service] === "up" ? "UP" : state.health[service] === "down" ? "DOWN" : "..."}`;
      elements.healthStrip.appendChild(make("span", `health-chip ${state.health[service] === "up" ? "up" : state.health[service] === "down" ? "down" : "muted"}`, label));
    });
  }

  function markServiceUp(service) {
    state.health[service] = "up";
    renderHealth();
  }

  function markServiceDownIfUnavailable(service, error) {
    if (/unavailable|failed to fetch|fetch failed|connection refused/i.test(error.message)) {
      state.health[service] = "down";
      renderHealth();
    }
  }

  async function loadEvents() {
    const params = new URLSearchParams({
      size: "20",
      sort: "STARTS_AT_ASC"
    });
    const city = elements.cityFilter.value.trim();
    const category = elements.categoryFilter.value.trim();
    if (city) {
      params.set("city", city);
    }
    if (category) {
      params.set("category", category);
    }
    try {
      const page = await api(`/api/events?${params.toString()}`);
      markServiceUp("event");
      state.events = page.content || [];
      renderEventList();
      logActivity(`Loaded ${state.events.length} event${state.events.length === 1 ? "" : "s"}.`, "success");
      if (!state.selectedEvent && state.events.length > 0) {
        await selectEvent(state.events[0].id);
      }
    } catch (error) {
      markServiceDownIfUnavailable("event", error);
      state.events = [];
      clear(elements.eventList);
      elements.eventList.appendChild(make("div", "error-state", error.message));
      logActivity(`Event service error: ${error.message}`, "error");
    }
  }

  function renderEventList() {
    clear(elements.eventList);
    if (state.events.length === 0) {
      elements.eventList.appendChild(make("div", "empty-state", "No events"));
      return;
    }
    state.events.forEach(event => {
      const button = make("button", `event-item ${state.selectedEvent && state.selectedEvent.id === event.id ? "active" : ""}`);
      button.type = "button";
      button.addEventListener("click", () => selectEvent(event.id));

      const top = make("div", "event-row");
      top.appendChild(make("span", "event-name", event.name));
      top.appendChild(make("span", `status-badge ${cssStatus(event.status)}`, event.status));

      const bottom = make("div", "event-row");
      bottom.appendChild(make("span", "event-time", dateLabel(event.startsAt)));
      bottom.appendChild(make("span", "price-pill", moneyLabel(event.startingPrice)));

      button.appendChild(top);
      button.appendChild(make("span", "event-meta", `${event.venueName} · ${event.city} · ${event.category}`));
      button.appendChild(bottom);
      elements.eventList.appendChild(button);
    });
  }

  async function selectEvent(eventId) {
    try {
      const detail = await api(`/api/events/${eventId}`);
      markServiceUp("event");
      const changed = !state.selectedEvent || state.selectedEvent.id !== detail.id;
      state.selectedEvent = detail;
      state.selectedSeat = null;
      if (changed) {
        state.lock = null;
        state.booking = null;
        state.payment = null;
      }
      renderEventList();
      await loadAvailability();
      logActivity(`Selected ${detail.name}.`, "success");
    } catch (error) {
      markServiceDownIfUnavailable("event", error);
      logActivity(`Event lookup failed: ${error.message}`, "error");
    }
  }

  async function loadAvailability() {
    if (!state.selectedEvent) {
      return;
    }
    try {
      state.availability = await api(`/api/events/${state.selectedEvent.id}/availability`);
      markServiceUp("event");
      if (state.selectedSeat) {
        state.selectedSeat = state.availability.seats.find(seat => seat.seatNumber === state.selectedSeat.seatNumber) || null;
      }
      renderEventSummary();
      renderSeatGrid();
      updateActionState();
    } catch (error) {
      markServiceDownIfUnavailable("event", error);
      state.availability = null;
      renderEventSummary();
      clear(elements.seatGrid);
      elements.seatGrid.appendChild(make("div", "error-state", error.message));
      logActivity(`Availability error: ${error.message}`, "error");
    }
  }

  function renderEventSummary() {
    clear(elements.eventSummary);
    if (!state.selectedEvent) {
      elements.eventSummary.appendChild(make("h2", "", "No event selected"));
      elements.eventSummary.appendChild(make("p", "muted-text", "Start services and refresh events."));
      return;
    }

    const event = state.selectedEvent;
    elements.eventSummary.appendChild(make("h2", "", event.name));
    elements.eventSummary.appendChild(make("p", "summary-line", `${event.venueName}, ${event.city}, ${event.country} · ${event.category} · ${dateLabel(event.startsAt)}`));

    const metrics = make("div", "metric-grid");
    [
      ["Total", state.availability ? state.availability.totalSeats : event.totalSeats],
      ["Available", state.availability ? state.availability.availableSeats : "-"],
      ["Locked", state.availability ? state.availability.lockedSeats : "-"],
      ["Booked", state.availability ? state.availability.bookedSeats : "-"]
    ].forEach(([label, value]) => {
      const metric = make("div", "metric");
      metric.appendChild(make("strong", "", String(value)));
      metric.appendChild(make("span", "metric-label", label));
      metrics.appendChild(metric);
    });
    elements.eventSummary.appendChild(metrics);
  }

  function renderSeatGrid() {
    clear(elements.seatGrid);
    if (!state.availability || state.availability.seats.length === 0) {
      elements.seatGrid.appendChild(make("div", "empty-state", "No seats"));
      return;
    }
    state.availability.seats
      .slice()
      .sort((left, right) => left.seatIndex - right.seatIndex)
      .forEach(seat => {
        const status = cssStatus(seat.status);
        const button = make("button", `seat-button ${status}${state.selectedSeat && state.selectedSeat.seatNumber === seat.seatNumber ? " selected" : ""}`);
        button.type = "button";
        button.title = `${seat.sectionName} ${seat.rowLabel} ${seat.seatNumber} ${moneyLabel(seat.price)}`;
        button.disabled = status === "booked";
        button.appendChild(make("span", "", seat.seatNumber));
        button.appendChild(make("small", "", status.toUpperCase()));
        button.addEventListener("click", () => {
          state.selectedSeat = seat;
          if (state.lock && state.lock.seatId !== seat.seatNumber) {
            state.lock = null;
          }
          updateActionState();
          renderSeatGrid();
        });
        elements.seatGrid.appendChild(button);
      });
  }

  function updateActionState() {
    const hasEvent = Boolean(state.selectedEvent);
    const hasSeat = Boolean(state.selectedSeat);
    const seatAvailable = hasSeat && state.selectedSeat.status === "AVAILABLE";
    const lockMatchesSeat = Boolean(state.lock && state.selectedSeat && state.lock.seatId === state.selectedSeat.seatNumber && state.lock.lockToken);
    const paymentId = state.payment && state.payment.paymentId || state.booking && state.booking.paymentId;

    elements.selectedEventText.textContent = state.selectedEvent ? state.selectedEvent.name : "None";
    elements.selectedSeatText.textContent = state.selectedSeat ? state.selectedSeat.seatNumber : "None";
    elements.selectedPriceText.textContent = state.selectedSeat ? moneyLabel(state.selectedSeat.price) : "None";
    elements.lockText.textContent = state.lock ? `${state.lock.status} · ${compact(state.lock.lockToken)}` : "None";
    elements.bookingText.textContent = state.booking ? `${state.booking.status} · ${compact(state.booking.bookingId)}` : "None";
    elements.paymentText.textContent = paymentId ? `${state.payment && state.payment.status ? state.payment.status : "REQUESTED"} · ${compact(paymentId)}` : "None";

    elements.refreshAvailabilityButton.disabled = !hasEvent;
    elements.lockButton.disabled = !hasEvent || !hasSeat || !seatAvailable;
    elements.bookButton.disabled = !hasEvent || !hasSeat || !lockMatchesSeat;
    elements.waitlistButton.disabled = !hasEvent;
    elements.pollBookingButton.disabled = !(state.booking && state.booking.bookingId);
    elements.checkPaymentButton.disabled = !paymentId;
    elements.simulatePaymentButton.disabled = !hasEvent;
  }

  async function lockSeat() {
    if (!state.selectedEvent || !state.selectedSeat) {
      return;
    }
    try {
      state.lock = await api("/api/lock-seat", {
        method: "POST",
        body: {
          eventId: state.selectedEvent.id,
          seatId: state.selectedSeat.seatNumber,
          userId: state.userId
        }
      });
      markServiceUp("booking");
      logActivity(`Locked seat ${state.lock.seatId}.`, "success");
      await loadAvailability();
      updateActionState();
    } catch (error) {
      markServiceDownIfUnavailable("booking", error);
      logActivity(`Seat lock failed: ${error.message}`, "error");
      updateActionState();
    }
  }

  async function bookSeat() {
    if (!state.selectedEvent || !state.selectedSeat || !state.lock) {
      return;
    }
    try {
      state.booking = await api("/api/book", {
        method: "POST",
        body: {
          eventId: state.selectedEvent.id,
          seatId: state.selectedSeat.seatNumber,
          userId: state.userId,
          lockToken: state.lock.lockToken,
          simulatePaymentFailure: false
        }
      });
      markServiceUp("booking");
      state.payment = state.booking.paymentId ? {
        paymentId: state.booking.paymentId,
        status: "REQUESTED"
      } : null;
      logActivity(`Booking ${compact(state.booking.bookingId)} requested.`, "success");
      updateActionState();
      window.setTimeout(() => pollBooking(true), 1200);
      window.setTimeout(() => loadAvailability(), 1800);
    } catch (error) {
      markServiceDownIfUnavailable("booking", error);
      logActivity(`Booking failed: ${error.message}`, "error");
      updateActionState();
    }
  }

  async function pollBooking(silent) {
    if (!state.booking || !state.booking.bookingId) {
      return;
    }
    try {
      state.booking = await api(`/api/booking/${state.booking.bookingId}`);
      markServiceUp("booking");
      if (state.booking.paymentId) {
        state.payment = {
          ...(state.payment || {}),
          paymentId: state.booking.paymentId
        };
      }
      if (!silent) {
        logActivity(`Booking status is ${state.booking.status}.`, "success");
      }
      updateActionState();
      await loadAvailability();
    } catch (error) {
      markServiceDownIfUnavailable("booking", error);
      if (!silent) {
        logActivity(`Booking lookup failed: ${error.message}`, "error");
      }
    }
  }

  async function joinWaitlist() {
    if (!state.selectedEvent) {
      return;
    }
    try {
      const response = await api("/api/waitlist", {
        method: "POST",
        body: {
          eventId: state.selectedEvent.id,
          userId: state.userId,
          requestedSeatId: state.selectedSeat ? state.selectedSeat.seatNumber : null
        }
      });
      markServiceUp("booking");
      logActivity(`Waitlist position ${response.position}.`, "success");
    } catch (error) {
      markServiceDownIfUnavailable("booking", error);
      logActivity(`Waitlist failed: ${error.message}`, "error");
    }
  }

  async function checkPayment() {
    const paymentId = state.payment && state.payment.paymentId || state.booking && state.booking.paymentId;
    if (!paymentId) {
      return;
    }
    try {
      state.payment = await api(`/api/payments/${paymentId}`);
      markServiceUp("payment");
      logActivity(`Payment status is ${state.payment.status}.`, "success");
      updateActionState();
    } catch (error) {
      markServiceDownIfUnavailable("payment", error);
      logActivity(`Payment lookup failed: ${error.message}`, "error");
    }
  }

  async function simulatePayment() {
    if (!state.selectedEvent) {
      return;
    }
    const amount = state.booking && state.booking.amount || state.selectedSeat && state.selectedSeat.price || state.selectedEvent.startingPrice;
    try {
      state.payment = await api("/api/payments", {
        method: "POST",
        body: {
          bookingId: state.booking && state.booking.bookingId || createId(),
          eventId: state.selectedEvent.id,
          userId: state.userId,
          amount: Number(amount && amount.amount || 0),
          currency: amount && amount.currency || "USD",
          simulateFailure: false
        }
      });
      markServiceUp("payment");
      logActivity(`Payment ${state.payment.status}.`, state.payment.status === "SUCCEEDED" ? "success" : "error");
      updateActionState();
    } catch (error) {
      markServiceDownIfUnavailable("payment", error);
      logActivity(`Payment failed: ${error.message}`, "error");
    }
  }

  function debounce(callback, delay) {
    let timer = 0;
    return function debounced() {
      window.clearTimeout(timer);
      timer = window.setTimeout(callback, delay);
    };
  }

  function bindEvents() {
    elements.userIdInput.value = state.userId;
    elements.userIdInput.addEventListener("change", () => {
      state.userId = elements.userIdInput.value.trim() || createId();
      elements.userIdInput.value = state.userId;
      window.localStorage.setItem("ticketing-user-id", state.userId);
      state.lock = null;
      updateActionState();
      logActivity("Customer changed.", "info");
    });
    const debouncedLoad = debounce(loadEvents, 350);
    elements.cityFilter.addEventListener("input", debouncedLoad);
    elements.categoryFilter.addEventListener("input", debouncedLoad);
    elements.refreshEventsButton.addEventListener("click", loadEvents);
    elements.refreshAvailabilityButton.addEventListener("click", loadAvailability);
    elements.lockButton.addEventListener("click", lockSeat);
    elements.bookButton.addEventListener("click", bookSeat);
    elements.waitlistButton.addEventListener("click", joinWaitlist);
    elements.pollBookingButton.addEventListener("click", () => pollBooking(false));
    elements.checkPaymentButton.addEventListener("click", checkPayment);
    elements.simulatePaymentButton.addEventListener("click", simulatePayment);
  }

  function init() {
    bindEvents();
    renderHealth();
    renderActivity();
    updateActionState();
    checkHealth();
    loadEvents();
    window.setInterval(checkHealth, 15000);
  }

  init();
})();
