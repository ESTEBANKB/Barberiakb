// ==========================================================
// BARBERÍA EL KB - Diagrama Relacional (actualizado)
// Incluye:
// - permisos por rol (permisos + rol_permiso)
// - tokens de recuperación (password_reset_tokens)
// - citas: motivo_estado + recordatorio_enviado
// - perfil: usuarios.foto_url + usuarios.notas (miniatura)
// Pegar en: https://dbdiagram.io/d
// ==========================================================

Table roles {
  id_rol bigint [pk, increment]
  codigo varchar(50) [not null, unique, note: 'ADMIN | BARBERO | CAJERO | CLIENTE']
  nombre varchar(80) [not null, unique]
  descripcion varchar(200)
}

Table permisos {
  id_permiso bigint [pk, increment]
  codigo varchar(50) [not null, unique, note: 'GESTIONAR_SERVICIOS | GESTIONAR_PRODUCTOS | GESTIONAR_USUARIOS | VER_REPORTES']
  nombre varchar(80) [not null, unique]
  descripcion varchar(200)
}

Table rol_permiso {
  id_rol_permiso bigint [pk, increment]
  id_rol bigint [not null, ref: > roles.id_rol]
  id_permiso bigint [not null, ref: > permisos.id_permiso]

  indexes {
    (id_rol, id_permiso) [unique]
  }
}

Table usuarios {
  id_usuario bigint [pk, increment]
  id_rol bigint [not null, ref: > roles.id_rol]
  documento varchar(50) [not null, unique]
  nombres varchar(80) [not null]
  apellidos varchar(80) [not null]
  correo varchar(150) [not null, unique]
  telefono varchar(20)
  foto_url varchar(255) [note: 'Miniatura de perfil /imagenes/perfiles/...']
  notas varchar(250)
  password_hash varchar(255) [not null]
  activo tinyint(1) [not null, default: 1]
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
  Note: 'Sin flags quemados: los permisos vienen de rol_permiso'
}

Table password_reset_tokens {
  id_token bigint [pk, increment]
  id_usuario bigint [not null, ref: > usuarios.id_usuario]
  token varchar(100) [not null, unique]
  expira_en datetime [not null]
  usado tinyint(1) [not null, default: 0]
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
  Note: 'Recuperación de contraseña (válido 1 hora)'
}

Table menus {
  id_menu bigint [pk, increment]
  nombre varchar(80) [not null]
  ruta varchar(150) [not null]
  icono varchar(50)
  orden int [not null, default: 0]
  visible tinyint(1) [not null, default: 1]
  activo tinyint(1) [not null, default: 1]
}

Table menu_rol {
  id_menu_rol bigint [pk, increment]
  id_menu bigint [not null, ref: > menus.id_menu]
  id_rol bigint [not null, ref: > roles.id_rol]
  visible tinyint(1) [not null, default: 1]

  indexes {
    (id_menu, id_rol) [unique]
  }
}

Table clientes {
  id_cliente bigint [pk, increment]
  id_usuario bigint [unique, ref: - usuarios.id_usuario, note: '1:1 opcional']
  documento varchar(50) [not null, unique]
  nombres varchar(80) [not null]
  apellidos varchar(80) [not null]
  correo varchar(150) [unique]
  telefono varchar(20)
  notas varchar(250)
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
}

Table servicios {
  id_servicio bigint [pk, increment]
  nombre varchar(120) [not null, unique]
  descripcion varchar(250)
  duracion_minutos int [not null]
  precio decimal(10,2) [not null]
  activo tinyint(1) [not null, default: 1]
}

Table productos {
  id_producto bigint [pk, increment]
  nombre varchar(120) [not null, unique]
  descripcion varchar(250)
  precio decimal(10,2) [not null]
  stock int [not null, default: 0]
  activo tinyint(1) [not null, default: 1]
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
}

Table citas {
  id_cita bigint [pk, increment]
  id_cliente bigint [not null, ref: > clientes.id_cliente]
  id_barbero bigint [not null, ref: > usuarios.id_usuario]
  id_servicio bigint [not null, ref: > servicios.id_servicio]
  fecha_hora datetime [not null]
  estado varchar(30) [not null, default: 'pendiente', note: 'pendiente | confirmada | atendida | cancelada | no_asistio']
  motivo_estado varchar(100) [note: 'Motivo al cancelar / no asistió']
  recordatorio_enviado tinyint(1) [not null, default: 0, note: 'Evita recordatorios repetidos']
  notas varchar(250)
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
}

Table ventas {
  id_venta bigint [pk, increment]
  id_usuario bigint [not null, ref: > usuarios.id_usuario]
  id_cliente bigint [ref: > clientes.id_cliente]
  total decimal(10,2) [not null, default: 0]
  metodo_pago varchar(30) [not null, note: 'efectivo | tarjeta | transferencia']
  fecha_venta timestamp [not null, default: `CURRENT_TIMESTAMP`]
}

Table venta_detalle {
  id_detalle bigint [pk, increment]
  id_venta bigint [not null, ref: > ventas.id_venta]
  id_producto bigint [not null, ref: > productos.id_producto]
  cantidad int [not null]
  precio_unitario decimal(10,2) [not null]
  subtotal decimal(10,2) [not null]
}

Table conversaciones {
  id_conversacion bigint [pk, increment]
  id_cita bigint [not null, unique, ref: - citas.id_cita]
  fecha_creacion timestamp [not null, default: `CURRENT_TIMESTAMP`]
}

Table mensajes {
  id_mensaje bigint [pk, increment]
  id_conversacion bigint [not null, ref: > conversaciones.id_conversacion]
  id_remitente bigint [not null, ref: > usuarios.id_usuario]
  cuerpo varchar(500) [not null]
  fecha_envio timestamp [not null, default: `CURRENT_TIMESTAMP`]
  leido tinyint(1) [not null, default: 0]
}
