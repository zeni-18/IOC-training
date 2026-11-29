const API_BASE = '/api';

// Tab Navigation
const tabButtons = document.querySelectorAll('.nav-btn');
const tabContents = document.querySelectorAll('.tab-content');

tabButtons.forEach(btn => {
    btn.addEventListener('click', () => {
        const targetTab = btn.getAttribute('data-tab');
        switchTab(targetTab);
    });
});

function switchTab(tabId) {
    tabButtons.forEach(b => {
        b.classList.toggle('active', b.getAttribute('data-tab') === tabId);
    });
    tabContents.forEach(content => {
        content.classList.toggle('active', content.id === tabId);
    });

    if (tabId === 'dashboard-view') {
        loadDashboardSummary();
    } else if (tabId === 'slots-view') {
        loadSlots();
    } else if (tabId === 'bookings-view') {
        loadBookings();
    }
}

// Alert helper
function showAlert(message, type = 'success') {
    const box = document.getElementById('alert-box');
    box.textContent = message;
    box.className = `alert ${type}`;
    box.classList.remove('hidden');
    setTimeout(() => {
        box.classList.add('hidden');
    }, 4000);
}

// ======================== DASHBOARD ========================
async function loadDashboardSummary() {
    try {
        const res = await fetch(`${API_BASE}/slots/summary`);
        if (!res.ok) throw new Error('Failed to fetch summary');
        const data = await res.json();
        document.getElementById('stat-total').textContent = data.totalSlots;
        document.getElementById('stat-available').textContent = data.availableSlots;
        document.getElementById('stat-booked').textContent = data.bookedSlots;
        document.getElementById('stat-bookings').textContent = data.totalBookings;
    } catch (err) {
        console.error(err);
    }
}

// ======================== SLOTS ========================
async function loadSlots() {
    try {
        const res = await fetch(`${API_BASE}/slots`);
        if (!res.ok) throw new Error('Failed to load slots');
        const slots = await res.json();
        const tbody = document.getElementById('slots-table-body');
        tbody.innerHTML = '';

        if (slots.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;">No parking slots found.</td></tr>';
            return;
        }

        slots.forEach(slot => {
            const tr = document.createElement('tr');
            const badgeClass = slot.status.toLowerCase() === 'available' ? 'badge-available' : 'badge-booked';
            tr.innerHTML = `
                <td>${slot.id}</td>
                <td><strong>${slot.slotNumber}</strong></td>
                <td>${slot.vehicleType}</td>
                <td>${slot.location}</td>
                <td><span class="badge ${badgeClass}">${slot.status}</span></td>
                <td>
                    <button class="btn btn-primary btn-sm" onclick="editSlot(${slot.id})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteSlot(${slot.id})">Delete</button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

function openSlotModal(slot = null) {
    const modal = document.getElementById('slot-modal');
    const form = document.getElementById('slot-form');
    form.reset();

    if (slot) {
        document.getElementById('slot-modal-title').textContent = 'Edit Parking Slot';
        document.getElementById('slot-id').value = slot.id;
        document.getElementById('slot-number').value = slot.slotNumber;
        document.getElementById('slot-vehicle-type').value = slot.vehicleType;
        document.getElementById('slot-location').value = slot.location;
        document.getElementById('slot-status').value = slot.status;
    } else {
        document.getElementById('slot-modal-title').textContent = 'Add Parking Slot';
        document.getElementById('slot-id').value = '';
        document.getElementById('slot-status').value = 'Available';
    }

    modal.classList.remove('hidden');
}

function closeSlotModal() {
    document.getElementById('slot-modal').classList.add('hidden');
}

async function editSlot(id) {
    try {
        const res = await fetch(`${API_BASE}/slots/${id}`);
        if (!res.ok) throw new Error('Failed to fetch slot details');
        const slot = await res.json();
        openSlotModal(slot);
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

async function deleteSlot(id) {
    if (!confirm('Are you sure you want to delete this parking slot?')) return;
    try {
        const res = await fetch(`${API_BASE}/slots/${id}`, { method: 'DELETE' });
        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || 'Failed to delete slot');
        }
        showAlert('Slot deleted successfully!');
        loadSlots();
        loadDashboardSummary();
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

document.getElementById('slot-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('slot-id').value;
    const slotData = {
        slotNumber: document.getElementById('slot-number').value.trim(),
        vehicleType: document.getElementById('slot-vehicle-type').value,
        location: document.getElementById('slot-location').value.trim(),
        status: document.getElementById('slot-status').value
    };

    try {
        const url = id ? `${API_BASE}/slots/${id}` : `${API_BASE}/slots`;
        const method = id ? 'PUT' : 'POST';

        const res = await fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(slotData)
        });

        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            throw new Error(err.message || 'Operation failed');
        }

        showAlert(id ? 'Slot updated successfully!' : 'Slot created successfully!');
        closeSlotModal();
        loadSlots();
        loadDashboardSummary();
    } catch (err) {
        showAlert(err.message, 'error');
    }
});

// ======================== BOOKINGS ========================
async function loadBookings() {
    try {
        const res = await fetch(`${API_BASE}/bookings`);
        if (!res.ok) throw new Error('Failed to load bookings');
        const bookings = await res.json();
        const tbody = document.getElementById('bookings-table-body');
        tbody.innerHTML = '';

        if (bookings.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" style="text-align:center;">No bookings found.</td></tr>';
            return;
        }

        bookings.forEach(b => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${b.id}</td>
                <td><strong>${b.customerName}</strong></td>
                <td>${b.vehicleNumber}</td>
                <td>${b.vehicleType}</td>
                <td>Slot ${b.parkingSlot ? b.parkingSlot.slotNumber : 'N/A'}</td>
                <td>${b.bookingDate}</td>
                <td>${b.startTime} - ${b.endTime}</td>
                <td>
                    <button class="btn btn-primary btn-sm" onclick="editBooking(${b.id})">Edit</button>
                    <button class="btn btn-danger btn-sm" onclick="deleteBooking(${b.id})">Cancel</button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

async function populateSlotDropdown(selectedSlotId = null) {
    const select = document.getElementById('booking-slot-select');
    select.innerHTML = '';

    const res = await fetch(`${API_BASE}/slots`);
    const slots = await res.json();

    // Show Available slots or the currently assigned slot if editing
    const allowed = slots.filter(s => s.status.toLowerCase() === 'available' || (selectedSlotId && s.id === selectedSlotId));

    if (allowed.length === 0) {
        select.innerHTML = '<option value="">No available slots</option>';
        return;
    }

    allowed.forEach(s => {
        const opt = document.createElement('option');
        opt.value = s.id;
        opt.textContent = `${s.slotNumber} (${s.vehicleType} - ${s.location}) [${s.status}]`;
        if (selectedSlotId && s.id === selectedSlotId) {
            opt.selected = true;
        }
        select.appendChild(opt);
    });
}

async function openBookingModal(booking = null) {
    const modal = document.getElementById('booking-modal');
    const form = document.getElementById('booking-form');
    form.reset();

    if (booking) {
        document.getElementById('booking-modal-title').textContent = 'Edit Booking';
        document.getElementById('booking-id').value = booking.id;
        document.getElementById('booking-customer').value = booking.customerName;
        document.getElementById('booking-vehicle-number').value = booking.vehicleNumber;
        document.getElementById('booking-vehicle-type').value = booking.vehicleType;
        document.getElementById('booking-date').value = booking.bookingDate;
        document.getElementById('booking-start-time').value = booking.startTime;
        document.getElementById('booking-end-time').value = booking.endTime;
        await populateSlotDropdown(booking.parkingSlot ? booking.parkingSlot.id : null);
    } else {
        document.getElementById('booking-modal-title').textContent = 'Create Booking';
        document.getElementById('booking-id').value = '';
        const today = new Date().toISOString().split('T')[0];
        document.getElementById('booking-date').value = today;
        await populateSlotDropdown();
    }

    modal.classList.remove('hidden');
}

function closeBookingModal() {
    document.getElementById('booking-modal').classList.add('hidden');
}

async function editBooking(id) {
    try {
        const res = await fetch(`${API_BASE}/bookings/${id}`);
        if (!res.ok) throw new Error('Failed to load booking');
        const b = await res.json();
        await openBookingModal(b);
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

async function deleteBooking(id) {
    if (!confirm('Are you sure you want to cancel this booking? The slot will become Available.')) return;
    try {
        const res = await fetch(`${API_BASE}/bookings/${id}`, { method: 'DELETE' });
        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.message || 'Failed to cancel booking');
        }
        showAlert('Booking cancelled successfully and slot freed!');
        loadBookings();
        loadDashboardSummary();
    } catch (err) {
        showAlert(err.message, 'error');
    }
}

document.getElementById('booking-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('booking-id').value;
    const slotId = document.getElementById('booking-slot-select').value;

    if (!slotId) {
        showAlert('Please select a valid parking slot.', 'error');
        return;
    }

    const bookingData = {
        customerName: document.getElementById('booking-customer').value.trim(),
        vehicleNumber: document.getElementById('booking-vehicle-number').value.trim(),
        vehicleType: document.getElementById('booking-vehicle-type').value,
        slotId: parseInt(slotId, 10),
        bookingDate: document.getElementById('booking-date').value,
        startTime: document.getElementById('booking-start-time').value,
        endTime: document.getElementById('booking-end-time').value
    };

    try {
        const url = id ? `${API_BASE}/bookings/${id}` : `${API_BASE}/bookings`;
        const method = id ? 'PUT' : 'POST';

        const res = await fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(bookingData)
        });

        if (!res.ok) {
            const err = await res.json().catch(() => ({}));
            throw new Error(err.message || 'Operation failed');
        }

        showAlert(id ? 'Booking updated successfully!' : 'Booking created successfully!');
        closeBookingModal();
        loadBookings();
        loadDashboardSummary();
    } catch (err) {
        showAlert(err.message, 'error');
    }
});

// Initial startup
loadDashboardSummary();
