-- Create the planned query indexes.

CREATE INDEX idx_orders_client_created
ON public.orders (client_id, created_at);

CREATE INDEX idx_orders_restaurant_status
ON public.orders (restaurant_id, status);

CREATE INDEX idx_orders_status
ON public.orders (status);

CREATE INDEX idx_categories_restaurant
ON public.categories (restaurant_id);

CREATE INDEX idx_menu_items_category
ON public.menu_items (category_id);

CREATE INDEX idx_addresses_user
ON public.addresses (user_id);
