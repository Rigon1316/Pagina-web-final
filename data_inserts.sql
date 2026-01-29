-- ============================================
-- SCRIPT DE DATOS DE EJEMPLO - GAMEREVIEWER (FINAL)
-- ============================================

-- IMPORTANTE: Asegúrate de que las tablas existan antes de ejecutar.

-- 1. INSERTAR NOTICIAS (Tabla: noticias)
INSERT INTO noticias (titulo, resumen, imagen_url, contenido, fecha_publicacion, activo, autor_id) VALUES
('GTA VI Anuncia Fecha de Tráiler 2', 'Rockstar Games ha confirmado que el próximo adelanto llegará el próximo mes, con detalles sobre el mapa y personajes.', 'https://images.unsplash.com/photo-1628260412297-a3377e45006f?w=800&q=80', 'Contenido completo...', NOW(), true, 1),
('Elden Ring: Shadow of the Erdtree Review', 'La expansión más esperada cumple con creces, ofreciendo un desafío brutal y un mundo fascinante por explorar.', 'https://images.unsplash.com/photo-1542751371-adc38448a05e?w=800&q=80', 'Contenido completo...', NOW(), true, 1),
('Nuevos Lanzamientos Indie de Agosto', 'Un repaso a las joyas ocultas que llegarán a Steam y consolas este mes. No te pierdas "Sea of Stars".', 'https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=800&q=80', 'Contenido completo...', NOW(), true, 1),
('Sony Presenta la PS5 Pro', 'Se filtran especificaciones técnicas de la supuesta revisión de mitad de generación de PlayStation.', 'https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?w=800&q=80', 'Contenido completo...', NOW(), true, 1),
('Xbox Game Pass sube de precio', 'Microsoft anuncia ajustes en las tarifas de su servicio de suscripción a partir del próximo mes en varias regiones.', 'https://images.unsplash.com/photo-1605901309584-818e25960b8f?w=800&q=80', 'Contenido completo...', NOW(), true, 1);

-- 2. INSERTAR SLIDES DE CARRUSEL (Tabla: carrusel_slides)
INSERT INTO carrusel_slides (titulo, subtitulo, imagen_url, texto_boton, url_boton, orden, activo) VALUES
('Evento de eSports 2025', 'Vive la final mundial de League of Legends en directo desde nuestra plataforma.', 'https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1920&q=80', 'Ver Transmisión', '/esports', 1, true),
('Análisis Exclusivo: Starfield', 'Exploramos cada rincón de la galaxia en nuestra reseña profunda del RPG de Bethesda.', 'https://images.unsplash.com/photo-1466611653911-95081537e5b7?w=1920&q=80', 'Leer Reseña', '/reviews/starfield', 2, true),
('Rebajas de Verano', 'Descuentos de hasta el 70% en títulos AAA seleccionados por tiempo limitado.', 'https://images.unsplash.com/photo-1552820728-8b83bb6b773f?w=1920&q=80', 'Ver Ofertas', '/ofertas', 3, true);

-- 3. INSERTAR REDES SOCIALES (Tabla: redes_sociales)
INSERT INTO redes_sociales (nombre, icono_url, url) VALUES
('Facebook', 'bi bi-facebook', 'https://facebook.com'),
('Twitter', 'bi bi-twitter-x', 'https://twitter.com'),
('Instagram', 'bi bi-instagram', 'https://instagram.com'),
('Discord', 'bi bi-discord', 'https://discord.com'),
('YouTube', 'bi bi-youtube', 'https://youtube.com');

-- 4. INSERTAR MARCAS ASOCIADAS (Tabla: marcas_asociadas)
INSERT INTO marcas_asociadas (nombre, logo_url, url) VALUES
('PlayStation', 'https://upload.wikimedia.org/wikipedia/commons/4/4e/Playstation_logo_colour.svg', 'https://playstation.com'),
('Xbox', 'https://upload.wikimedia.org/wikipedia/commons/f/f9/Xbox_one_logo.svg', 'https://xbox.com'),
('Nintendo', 'https://upload.wikimedia.org/wikipedia/commons/0/0d/Nintendo.svg', 'https://nintendo.com'),
('Steam', 'https://upload.wikimedia.org/wikipedia/commons/8/83/Steam_icon_logo.svg', 'https://store.steampowered.com'),
('Epic Games', 'https://upload.wikimedia.org/wikipedia/commons/3/31/Epic_Games_logo.svg', 'https://epicgames.com');

-- 5. INSERTAR LOGO (Tabla: logos)
INSERT INTO logos (nombre, descripcion, url_imagen, formato, ancho, alto, activo) VALUES
('Logo Principal', 'Logo oficial Gamer', 'https://cdn-icons-png.flaticon.com/512/3408/3408506.png', 'PNG', 512, 512, true);
