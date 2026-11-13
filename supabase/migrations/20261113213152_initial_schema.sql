
-- ============================================
-- TawsilFood - Initial Database Schema
-- PostgreSQL / Supabase
-- ============================================

-- 1. CREATE ENUM TYPES
CREATE TYPE public.user_role AS ENUM (
    'ADMIN',
    'RESTAURANT_OWNER',
    'CLIENT',
    'DELIVERY'
);

CREATE TYPE public.user_status AS ENUM (
    'PENDING',
    'ACTIVE',
    'SUSPENDED'
);

CREATE TYPE public.order_status AS ENUM (
    'CREATED',
    'ACCEPTED',
    'AVAILABLE_FOR_DELIVERY',
    'ASSIGNED',
    'PICKED_UP',
    'DELIVERED',
    'REJECTED',
    'CANCELLED'
);

-- ============================================
-- 2. USERS
-- ============================================

CREATE TABLE public.users (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    nom TEXT NOT NULL,
    prenom TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    telephone TEXT,
    role public.user_role NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    status public.user_status NOT NULL DEFAULT 'ACTIVE',
    fcm_token TEXT
);

-- ============================================
-- 3. ADDRESSES
-- ============================================

CREATE TABLE public.addresses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.users(id),
    label TEXT NOT NULL,
    adresse TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL
);

-- ============================================
-- 4. RESTAURANTS
-- ============================================

CREATE TABLE public.restaurants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nom TEXT NOT NULL,
    description TEXT,
    adresse TEXT NOT NULL,
    logo_url TEXT,
    cover_url TEXT,
    owner_id UUID NOT NULL REFERENCES public.users(id),
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    commission_rate NUMERIC(4,3)
        CHECK (commission_rate BETWEEN 0 AND 1),
    delivery_fee NUMERIC(10,3)
        CHECK (delivery_fee >= 0),
    is_active BOOLEAN DEFAULT TRUE
);

-- ============================================
-- 5. CATEGORIES
-- ============================================

CREATE TABLE public.categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    restaurant_id UUID REFERENCES public.restaurants(id)
        ON DELETE CASCADE,
    nom TEXT NOT NULL
);

-- ============================================
-- 6. MENU ITEMS
-- ============================================

CREATE TABLE public.menu_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID REFERENCES public.categories(id)
        ON DELETE CASCADE,
    nom TEXT NOT NULL,
    description TEXT,
    prix NUMERIC(10,3) CHECK (prix >= 0),
    image_url TEXT,
    is_available BOOLEAN DEFAULT TRUE
);

-- ============================================
-- 7. ORDERS
-- ============================================

CREATE TABLE public.orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id UUID NOT NULL REFERENCES public.users(id),
    restaurant_id UUID NOT NULL REFERENCES public.restaurants(id),
    delivery_id UUID REFERENCES public.users(id),
    address_id UUID NOT NULL REFERENCES public.addresses(id),

    status public.order_status NOT NULL DEFAULT 'CREATED',

    total_price NUMERIC(10,3) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW(),

    subtotal NUMERIC(10,3) NOT NULL,
    delivery_fee NUMERIC(10,3) NOT NULL,
    platform_profit NUMERIC(10,3) NOT NULL,

    rejection_reason TEXT,

    driver_latitude DOUBLE PRECISION,
    driver_longitude DOUBLE PRECISION,
    driver_location_updated_at TIMESTAMPTZ,

    updated_at TIMESTAMPTZ DEFAULT NOW(),

    CONSTRAINT valid_rejection_reason
        CHECK (
            status <> 'REJECTED'
            OR NULLIF(TRIM(rejection_reason), '') IS NOT NULL
        )
);

-- ============================================
-- 8. ORDER ITEMS
-- ============================================

CREATE TABLE public.order_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID REFERENCES public.orders(id)
        ON DELETE CASCADE,
    menu_item_id UUID NOT NULL REFERENCES public.menu_items(id),
    quantite INTEGER CHECK (quantite > 0),
    prix_unitaire NUMERIC(10,3) NOT NULL,
    commission_amount NUMERIC(10,3) NOT NULL
);

-- ============================================
-- END OF INITIAL DATABASE SCHEMA
-- ============================================
