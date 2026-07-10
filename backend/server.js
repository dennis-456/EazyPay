const express = require('express');
const axios = require('axios');
const moment = require('moment');
const bodyParser = require('body-parser');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(bodyParser.json());

// Helper function to get M-Pesa Access Token
const getAccessToken = async () => {
    const consumerKey = process.env.MPESA_CONSUMER_KEY;
    const consumerSecret = process.env.MPESA_CONSUMER_SECRET;
    const auth = Buffer.from(`${consumerKey}:${consumerSecret}`).toString('base64');

    try {
        const response = await axios.get(
            'https://sandbox.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials',
            {
                headers: {
                    Authorization: `Basic ${auth}`,
                },
            }
        );
        return response.data.access_token;
    } catch (error) {
        console.error('Error getting access token:', error.response ? error.response.data : error.message);
        throw new Error('Failed to get M-Pesa access token');
    }
};

// POST /api/stkpush - Initiate STK Push
app.post('/api/stkpush', async (req, res) => {
    let { phone, amount } = req.body;

    if (!phone || !amount) {
        return res.status(400).json({ success: false, message: 'Phone and amount are required' });
    }

    // Format phone to 2547XXXXXXXX
    if (phone.startsWith('0')) {
        phone = '254' + phone.substring(1);
    } else if (phone.startsWith('+')) {
        phone = phone.substring(1);
    }

    try {
        const accessToken = await getAccessToken();
        const timestamp = moment().format('YYYYMMDDHHmmss');
        const shortCode = process.env.MPESA_SHORTCODE;
        const passkey = process.env.MPESA_PASSKEY;
        const password = Buffer.from(`${shortCode}${passkey}${timestamp}`).toString('base64');

        const stkPushData = {
            BusinessShortCode: shortCode,
            Password: password,
            Timestamp: timestamp,
            TransactionType: 'CustomerPayBillOnline',
            Amount: amount,
            PartyA: phone,
            PartyB: shortCode,
            PhoneNumber: phone,
            CallBackURL: process.env.MPESA_CALLBACK_URL,
            AccountReference: 'FeeTracker',
            TransactionDesc: 'Payment for Fees',
        };

        const response = await axios.post(
            'https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest',
            stkPushData,
            {
                headers: {
                    Authorization: `Bearer ${accessToken}`,
                },
            }
        );

        res.status(200).json({
            success: true,
            message: 'STK Push initiated successfully',
            data: response.data
        });

    } catch (error) {
        const errorMsg = error.response ? error.response.data : error.message;
        console.error('STK Push Error:', errorMsg);
        res.status(500).json({
            success: false,
            message: 'Failed to initiate STK Push',
            error: errorMsg
        });
    }
});

// POST /api/stkpush/callback - Receive M-Pesa Callback
app.post('/api/stkpush/callback', (req, res) => {
    console.log('--- M-PESA CALLBACK RECEIVED ---');
    console.log(JSON.stringify(req.body, null, 2));

    const callbackData = req.body.Body.stkCallback;
    const resultCode = callbackData.ResultCode;
    const resultDesc = callbackData.ResultDesc;

    if (resultCode === 0) {
        // Success
        console.log('Payment Successful:', resultDesc);
        // Here you would update your database (e.g., Firebase) to mark the payment as received
    } else {
        // Failure
        console.log('Payment Failed:', resultDesc);
    }

    res.json({ ResultCode: 0, ResultDesc: 'Accepted' });
});

app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
});
