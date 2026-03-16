const mongoose = require('mongoose');

const ActivitySchema = new mongoose.Schema({
    deviceId: { type: String, required: true },
    type: { type: String, required: true, enum: ['notification', 'sms', 'location', 'system'] },
    data: { type: mongoose.Schema.Types.Mixed, required: true },
    timestamp: { type: Date, default: Date.now }
});

// Indexing for faster queries by device and type
ActivitySchema.index({ deviceId: 1, type: 1, timestamp: -1 });

module.exports = mongoose.model('Activity', ActivitySchema);
