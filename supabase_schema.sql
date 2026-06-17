-- Supabase Database Schema for Disaster Management System
-- Project URL: https://coqnlmlstaegkxhbcjzo.supabase.co
-- Use the provided anon key in your app configuration
-- Run this SQL in your Supabase SQL Editor

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT auth.uid(),
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    phone TEXT NOT NULL,
    address TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create disasters table
CREATE TABLE IF NOT EXISTS disasters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    disaster_type TEXT NOT NULL,
    description TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    severity TEXT DEFAULT 'Medium',
    reported_by UUID REFERENCES users(id),
    status TEXT DEFAULT 'Active',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create helplines table
CREATE TABLE IF NOT EXISTS helplines (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    type TEXT NOT NULL,
    phone_number TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    address TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Create help_requests table
CREATE TABLE IF NOT EXISTS help_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    message TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    status TEXT DEFAULT 'Pending',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- Enable Row Level Security
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE disasters ENABLE ROW LEVEL SECURITY;
ALTER TABLE helplines ENABLE ROW LEVEL SECURITY;
ALTER TABLE help_requests ENABLE ROW LEVEL SECURITY;

-- Create policies for users table
CREATE POLICY "Users can view their own profile" ON users
    FOR SELECT USING (auth.uid() = id);

CREATE POLICY "Users can update their own profile" ON users
    FOR UPDATE USING (auth.uid() = id);

CREATE POLICY "Anyone can register" ON users
    FOR INSERT TO anon, authenticated WITH CHECK (true);

-- Create policies for disasters table
CREATE POLICY "Anyone can view disasters" ON disasters
    FOR SELECT TO authenticated USING (true);

CREATE POLICY "Authenticated users can report disasters" ON disasters
    FOR INSERT TO authenticated WITH CHECK (auth.uid() = reported_by);

-- Create policies for helplines table
CREATE POLICY "Anyone can view helplines" ON helplines
    FOR SELECT USING (true);

-- Create policies for help_requests table
CREATE POLICY "Users can view their own help requests" ON help_requests
    FOR SELECT USING (auth.uid() = user_id);

CREATE POLICY "Users can create help requests" ON help_requests
    FOR INSERT WITH CHECK (auth.uid() = user_id);

-- Insert sample helpline data
INSERT INTO helplines (name, type, phone_number, latitude, longitude, address) VALUES
('City Hospital', 'Hospital', '108', 28.6139, 77.2090, 'Connaught Place, New Delhi'),
('Police Station', 'Police', '100', 28.6139, 77.2090, 'Parliament Street, New Delhi'),
('Fire Station', 'Fire Station', '101', 28.6139, 77.2090, 'Rajouri Garden, New Delhi'),
('Rescue Team', 'Rescue', '1070', 28.6139, 77.2090, 'Karol Bagh, New Delhi');

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_disasters_updated_at BEFORE UPDATE ON disasters
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_help_requests_updated_at BEFORE UPDATE ON help_requests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();