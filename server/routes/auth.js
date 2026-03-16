const express = require('express');
const router = express.Router();
const jwt = require('jsonwebtoken');
const User = require('../models/User');

const JWT_SECRET = process.env.JWT_SECRET || 'datapilot-super-secret-key';

// Mock Registration
router.post('/register', async (req, res) => {
    try {
        const { email, password } = req.body;
        // VERY Basic mock auth for scaffolding purposes
        let user = await User.findOne({ email });
        if (!user) {
            user = new User({ email, passwordHash: password }); // No bcrypt for mock
            await user.save();
        }

        const token = jwt.sign({ userId: user._id }, JWT_SECRET, { expiresIn: '7d' });
        res.json({ token, user: { email: user.email, id: user._id } });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// Mock Login
router.post('/login', async (req, res) => {
    try {
        const { email, password } = req.body;
        const user = await User.findOne({ email });
        if (!user || user.passwordHash !== password) {
            return res.status(401).json({ error: 'Invalid credentials' });
        }

        const token = jwt.sign({ userId: user._id }, JWT_SECRET, { expiresIn: '7d' });
        res.json({ token, user: { email: user.email, id: user._id } });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

module.exports = router;
