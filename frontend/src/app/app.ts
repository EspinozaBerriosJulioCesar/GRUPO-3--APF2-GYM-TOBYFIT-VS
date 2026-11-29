import { ChangeDetectionStrategy, ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GymApiService } from './services/gym-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  changeDetection: ChangeDetectionStrategy.Default,
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  vista = 'inicio';
  mensaje = '';
  error = '';

  membresias: any[] = [];
  productos: any[] = [];
  rutinas: any[] = [];
  promociones: any[] = [];
  usuarios: any[] = [];
  inscripciones: any[] = [];
  inscripcionForm: any = { usuarioId: null, membresiaId: null };
  asignacionesRutinas: any[] = [];
  asignacionRutinaForm: any = { usuarioId: null, rutinaId: null };

  loginForm: any = { correo: '', contrasena: '' };

  registroForm: any = {
    nombre: '', apellido: '', telefono: '',
    edad: null, correo: '', contrasena: ''
  };

  usuarioForm: any = {
    id: null, nombre: '', apellido: '',
    telefono: '', edad: null, correo: '', rol: 'USUARIO'
  };

  membresiaForm: any = {
    id: null, nombre: '', duracionDias: 30,
    precio: 0, descripcion: '', activa: true
  };

  productoForm: any = {
    id: null, nombre: '', categoria: '',
    genero: 'UNISEX', precio: 0, imagenPrincipal: '',
    imagenes: '', modelos: '', activo: true
  };

  rutinaForm: any = {
    id: null, nombre: '', objetivo: '',
    nivel: 'Principiante', duracionSemanas: 4,
    descripcion: ''
  };

  promocionForm: any = {
    id: null, nombre: '', categoria: 'Membresías',
    descripcion: '', inicio: '', fin: '',
    precio: 0, activa: true
  };

  promocionValidacion: any = { id: null, precioOriginal: 0 };
  resultadoValidacionPromocion: any = null;
  cargandoValidacionPromocion = false;

  slideActual = 0;
  menuMovilAbierto = false;

  slideSiguiente(): void {
    this.slideActual = (this.slideActual + 1) % 3;
    this.cdr.markForCheck();
  }

  slideAnterior(): void {
    this.slideActual = (this.slideActual - 1 + 3) % 3;
    this.cdr.markForCheck();
  }

  toggleMenuMovil(): void {
    this.menuMovilAbierto = !this.menuMovilAbierto;
    this.cdr.markForCheck();
  }

  constructor(private api: GymApiService, private cdr: ChangeDetectorRef) {}

  get sesionActiva(): boolean {
    const token = localStorage.getItem('token');
    if (!token) return false;
    try {
      const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return Number(payload.exp) * 1000 > Date.now();
    } catch { return false; }
  }

  get rol(): string {
    return this.sesionActiva ? (localStorage.getItem('rol') || 'USUARIO') : 'INVITADO';
  }

  // Solo controla la presentación; el servidor vuelve a comprobar el rol de la BD.
  get esAdmin(): boolean { return this.rol === 'ADMIN'; }


  ngOnInit(): void {
    this.cargarMembresias();
    this.cargarProductos();
    this.cargarRutinas();
    this.cargarPromociones();
  }

  mostrar(vista: string): void {
    this.menuMovilAbierto = false;
    if ((vista === 'usuarios' || vista === 'inscripciones' || vista === 'asignaciones') && !this.esAdmin) {
      this.error = 'Solo el administrador puede gestionar usuarios.';
      return;
    }
    this.vista = vista;
    this.mensaje = '';
    this.error = '';

    if (vista === 'membresias') this.cargarMembresias();
    if (vista === 'productos') this.cargarProductos();
    if (vista === 'rutinas') this.cargarRutinas();
    if (vista === 'promociones') this.cargarPromociones();
    if (vista === 'usuarios') this.cargarUsuarios();
    if (vista === 'inscripciones') {
      this.cargarMembresias();
      this.cargarUsuarios();
      this.cargarInscripciones();
    }
    if (vista === 'asignaciones') {
      this.cargarUsuarios();
      this.cargarRutinas();
      this.cargarAsignacionesRutinas();
    }
  }

  private resultado(exito: string, accion: any, alFinalizar?: () => void): void {
    this.error = '';
    this.mensaje = '';
    accion.subscribe({
      next: () => {
        this.cdr.markForCheck();
        this.mensaje = exito;
        if (alFinalizar) alFinalizar();
      },
      error: (e: any) => {
        this.cdr.markForCheck();
        this.mensaje = '';
        this.error = e.error?.error || e.error?.mensaje ||
          e.error?.message || 'No se pudo completar la operación. Verifica tus permisos.';
      }
    });
  }

  iniciarSesion(): void {
    this.error = '';
    this.api.login(this.loginForm).subscribe({
      next: (r: any) => {
        this.cdr.markForCheck();
        localStorage.setItem('token', r.token);
        localStorage.setItem('rol', r.rol);
        this.loginForm.contrasena = '';
        this.mensaje = 'Inicio de sesión correcto.';
        this.vista = 'inicio';
        this.usuarios = [];
        if (this.esAdmin) this.cargarUsuarios();
      },
      error: (e: any) => {
        this.cdr.markForCheck();
        this.error = e.error?.error || 'Correo o contraseña incorrectos.';
      }
    });
  }

  registrarUsuario(): void {
    this.error = '';
    this.api.registrar(this.registroForm).subscribe({
      next: () => {
        this.cdr.markForCheck();
        this.mensaje = 'Usuario registrado correctamente.';
        this.registroForm = {
          nombre: '', apellido: '', telefono: '',
          edad: null, correo: '', contrasena: ''
        };
      },
      error: (e: any) => {
        this.cdr.markForCheck();
        this.error = e.error?.error || 'No se pudo registrar el usuario.';
      }
    });
  }

  cerrarSesion(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('rol');
    this.usuarios = [];
    this.nuevoUsuario();
    this.mostrar('inicio');
    this.mensaje = 'Sesión cerrada.';
  }

  // --- MEMBRESÍAS ---
  cargarMembresias(): void {
    this.api.listarMembresias().subscribe({
      next: (r: any[]) => { this.membresias = r || []; this.cdr.markForCheck(); },
      error: () => {
        if (this.vista === 'membresias') {
          this.error = 'No se pudieron cargar las membresías.';
        }
        this.cdr.markForCheck();
      }
    });
  }

  guardarMembresia(): void {
    const peticion = this.membresiaForm.id
      ? this.api.actualizarMembresia(this.membresiaForm.id, this.membresiaForm)
      : this.api.crearMembresia(this.membresiaForm);

    this.resultado('Membresía guardada correctamente.', peticion, () => {
      this.cargarMembresias();
      this.nuevaMembresia();
    });
  }

  editarMembresia(item: any): void {
    this.membresiaForm = { ...item };
  }

  eliminarMembresia(id: number): void {
    if (confirm('¿Estás seguro de eliminar esta membresía?')) {
      this.resultado('Membresía eliminada.', this.api.eliminarMembresia(id), () => {
        this.cargarMembresias();
        if (this.membresiaForm.id === id) this.nuevaMembresia();
      });
    }
  }

  nuevaMembresia(): void {
    this.membresiaForm = {
      id: null, nombre: '', duracionDias: 30,
      precio: 0, descripcion: '', activa: true
    };
  }

  // --- PRODUCTOS ---
  cargarProductos(): void {
    this.api.listarProductos().subscribe({
      next: (r: any[]) => { this.productos = r || []; this.cdr.markForCheck(); },
      error: () => {
        if (this.vista === 'productos') {
          this.error = 'No se pudieron cargar los productos.';
        }
        this.cdr.markForCheck();
      }
    });
  }

  guardarProducto(): void {
    const peticion = this.productoForm.id
      ? this.api.actualizarProducto(this.productoForm.id, this.productoForm)
      : this.api.crearProducto(this.productoForm);

    this.resultado('Producto guardado correctamente.', peticion, () => {
      this.cargarProductos();
      this.nuevoProducto();
    });
  }

  editarProducto(item: any): void {
    this.productoForm = { ...item };
  }

  eliminarProducto(id: number): void {
    if (confirm('¿Estás seguro de eliminar este producto?')) {
      this.resultado('Producto eliminado.', this.api.eliminarProducto(id), () => {
        this.cargarProductos();
        if (this.productoForm.id === id) this.nuevoProducto();
      });
    }
  }

  nuevoProducto(): void {
    this.productoForm = {
      id: null, nombre: '', categoria: '',
      genero: 'UNISEX', precio: 0, imagenPrincipal: '',
      imagenes: '', modelos: '', activo: true
    };
  }

  // --- RUTINAS ---
  cargarRutinas(): void {
    this.api.listarRutinas().subscribe({
      next: (r: any[]) => { this.rutinas = r || []; this.cdr.markForCheck(); },
      error: () => {
        if (this.vista === 'rutinas') {
          this.error = 'No se pudieron cargar las rutinas.';
        }
        this.cdr.markForCheck();
      }
    });
  }

  guardarRutina(): void {
    const peticion = this.rutinaForm.id
      ? this.api.actualizarRutina(this.rutinaForm.id, this.rutinaForm)
      : this.api.crearRutina(this.rutinaForm);

    this.resultado('Rutina guardada correctamente.', peticion, () => {
      this.cargarRutinas();
      this.nuevaRutina();
    });
  }

  editarRutina(item: any): void {
    this.rutinaForm = { ...item };
  }

  eliminarRutina(id: number): void {
    if (confirm('¿Estás seguro de eliminar esta rutina?')) {
      this.resultado('Rutina eliminada.', this.api.eliminarRutina(id), () => {
        this.cargarRutinas();
        if (this.rutinaForm.id === id) this.nuevaRutina();
      });
    }
  }

  nuevaRutina(): void {
    this.rutinaForm = {
      id: null,
      nombre: '',
      objetivo: '',
      nivel: 'Principiante',
      duracionSemanas: 4,
      descripcion: ''
    };
  }

  // --- PROMOCIONES ---
  cargarPromociones(): void {
    this.api.listarPromociones().subscribe({
      next: (r: any[]) => { this.promociones = r || []; this.cdr.markForCheck(); },
      error: () => {
        if (this.vista === 'promociones') {
          this.error = 'No se pudieron cargar las promociones.';
        }
        this.cdr.markForCheck();
      }
    });
  }

  guardarPromocion(): void {
    if (this.promocionForm.fin < this.promocionForm.inicio) {
      this.error = 'La fecha final no puede ser anterior a la inicial.';
      return;
    }
    const peticion = this.promocionForm.id
      ? this.api.actualizarPromocion(this.promocionForm.id, this.promocionForm)
      : this.api.crearPromocion(this.promocionForm);

    this.resultado('Promoción guardada correctamente.', peticion, () => {
      this.cargarPromociones();
      this.nuevaPromocion();
    });
  }

  editarPromocion(item: any): void {
    this.promocionForm = { ...item };
  }

  eliminarPromocion(id: number): void {
    if (confirm('¿Estás seguro de eliminar esta promoción?')) {
      this.resultado('Promoción eliminada.', this.api.eliminarPromocion(id), () => {
        this.cargarPromociones();
        if (this.promocionForm.id === id) this.nuevaPromocion();
      });
    }
  }

  nuevaPromocion(): void {
    this.promocionForm = {
      id: null,
      nombre: '',
      categoria: 'Membresías',
      descripcion: '',
      inicio: '',
      fin: '',
      precio: 0,
      activa: true
    };
  }

  validarYAplicarPromocion(): void {
    const id = Number(this.promocionValidacion.id);
    const precioOriginal = Number(this.promocionValidacion.precioOriginal);

    this.error = '';
    this.mensaje = '';
    this.resultadoValidacionPromocion = null;

    if (!id || !Number.isFinite(precioOriginal) || precioOriginal <= 0) {
      this.error = 'Selecciona una promoción e ingresa un precio original mayor que cero.';
      return;
    }

    this.cargandoValidacionPromocion = true;

    this.api.validarPromocion(id, precioOriginal).subscribe({
      next: (respuesta: any) => {
        this.resultadoValidacionPromocion = respuesta;
        this.cargandoValidacionPromocion = false;
        this.cdr.markForCheck();
      },
      error: (e: any) => {
        this.cargandoValidacionPromocion = false;
        this.error = e.error?.mensaje || e.error?.message ||
          'No se pudo validar la promoción. Comprueba tu sesión y vuelve a intentarlo.';
        this.cdr.markForCheck();
      }
    });
  }
  // --- INSCRIPCIONES ---
  cargarInscripciones(): void {
    if (!this.esAdmin) {
      this.inscripciones = [];
      return;
    }
    this.api.listarInscripciones().subscribe({
      next: (r: any[]) => {
        this.inscripciones = r || [];
        this.cdr.markForCheck();
      },
      error: () => {
        this.error = 'No se pudieron cargar las inscripciones.';
        this.cdr.markForCheck();
      }
    });
  }

  guardarInscripcion(): void {
    if (!this.inscripcionForm.usuarioId || !this.inscripcionForm.membresiaId) {
      this.error = 'Selecciona un usuario y una membresía.';
      return;
    }
    this.resultado(
      'Inscripción registrada correctamente.',
      this.api.crearInscripcion({
        usuarioId: Number(this.inscripcionForm.usuarioId),
        membresiaId: Number(this.inscripcionForm.membresiaId)
      }),
      () => {
        this.inscripcionForm = { usuarioId: null, membresiaId: null };
        this.cargarInscripciones();
      }
    );
  }
  // --- ASIGNACIONES DE RUTINAS ---
  cargarAsignacionesRutinas(): void {
    if (!this.esAdmin) {
      this.asignacionesRutinas = [];
      return;
    }
    this.api.listarAsignacionesRutinas().subscribe({
      next: (r: any[]) => {
        this.asignacionesRutinas = r || [];
        this.cdr.markForCheck();
      },
      error: () => {
        this.error = 'No se pudieron cargar las asignaciones de rutinas.';
        this.cdr.markForCheck();
      }
    });
  }

  guardarAsignacionRutina(): void {
    if (!this.asignacionRutinaForm.usuarioId || !this.asignacionRutinaForm.rutinaId) {
      this.error = 'Selecciona un usuario y una rutina.';
      return;
    }

    this.resultado(
      'Rutina asignada correctamente.',
      this.api.crearAsignacionRutina({
        usuarioId: Number(this.asignacionRutinaForm.usuarioId),
        rutinaId: Number(this.asignacionRutinaForm.rutinaId)
      }),
      () => {
        this.asignacionRutinaForm = { usuarioId: null, rutinaId: null };
        this.cargarAsignacionesRutinas();
      }
    );
  }
  // --- USUARIOS ---
  cargarUsuarios(): void {
    if (!this.esAdmin) { this.usuarios = []; return; }
    this.api.listarUsuarios().subscribe({
      next: (r: any[]) => { this.usuarios = r || []; this.cdr.markForCheck(); },
      error: () => { this.error = 'No se pudieron cargar los usuarios. Inicia sesión como administrador.'; this.cdr.markForCheck(); }
    });
  }

  editarUsuario(item: any): void {
    this.usuarioForm = {
      id: item.id,
      nombre: item.nombre,
      apellido: item.apellido,
      telefono: item.telefono,
      edad: item.edad,
      correo: item.correo,
      rol: item.rol
    };
  }

  nuevoUsuario(): void {
    this.usuarioForm = {
      id: null, nombre: '', apellido: '',
      telefono: '', edad: null, correo: '', rol: 'USUARIO'
    };
  }

  actualizarUsuario(): void {
    if (!this.usuarioForm.id) {
      this.error = 'Selecciona un usuario de la lista para editar.';
      return;
    }

    const datos = { ...this.usuarioForm };

    this.resultado('Usuario actualizado correctamente.', this.api.actualizarUsuario(datos.id, datos), () => {
      this.cargarUsuarios();
      this.nuevoUsuario();
    });
  }

  eliminarUsuario(id: number): void {
    if (confirm('¿Estás seguro de eliminar este usuario?')) {
      this.resultado('Usuario eliminado.', this.api.eliminarUsuario(id), () => {
        this.cargarUsuarios();
        if (this.usuarioForm.id === id) this.nuevoUsuario();
      });
    }
  }
}
