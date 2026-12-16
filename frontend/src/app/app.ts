import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { environment } from '../environments/environment';

type Campo = { key: string; label: string; type: 'text' | 'number' | 'select' };
type Seccion = { ruta: string; nombre: string; campos: Campo[]; modo: 'crud' | 'transaccion' | 'stock' };

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  readonly api = environment.apiUrl;
  readonly secciones: Seccion[] = [
    { ruta: 'categorias', nombre: 'Categorías', modo: 'crud', campos: [
      { key: 'nombre', label: 'Nombre', type: 'text' }] },
    { ruta: 'productos', nombre: 'Catálogo', modo: 'crud', campos: [
      { key: 'nombre', label: 'Nombre', type: 'text' },
      { key: 'descripcion', label: 'Descripción', type: 'text' },
      { key: 'precio', label: 'Precio', type: 'number' }] },
    { ruta: 'proveedores', nombre: 'Proveedores', modo: 'crud', campos: [
      { key: 'nombre', label: 'Nombre', type: 'text' },
      { key: 'documento', label: 'Documento', type: 'text' },
      { key: 'telefono', label: 'Teléfono', type: 'text' }] },
    { ruta: 'inventario', nombre: 'Inventario', modo: 'stock', campos: [
      { key: 'productoId', label: 'ID producto', type: 'number' },
      { key: 'cantidad', label: 'Cantidad', type: 'number' },
      { key: 'tipo', label: 'Tipo', type: 'select' }] },
    { ruta: 'compras', nombre: 'Compras', modo: 'transaccion', campos: [
      { key: 'proveedorId', label: 'ID proveedor', type: 'number' }] },
    { ruta: 'ventas', nombre: 'Ventas', modo: 'transaccion', campos: [
      { key: 'cliente', label: 'Cliente', type: 'text' }] },
    { ruta: 'caja', nombre: 'Caja', modo: 'crud', campos: [
      { key: 'tipo', label: 'Tipo (INGRESO o EGRESO)', type: 'text' },
      { key: 'monto', label: 'Monto', type: 'number' },
      { key: 'referencia', label: 'Referencia', type: 'text' }] },
  ];
  actual = this.secciones[0];
  datos: Record<string, unknown>[] = [];
  formulario: Record<string, any> = {};
  items: { productoId: number | null; cantidad: number | null }[] = [];
  editId: number | null = null;
  mensaje = '';
  error = '';
  constructor(private http: HttpClient, private cambios: ChangeDetectorRef) {}
  ngOnInit() { this.seleccionar(this.actual); }
  seleccionar(s: Seccion) {
    this.actual = s; this.datos = []; this.limpiar(); this.mensaje = ''; this.error = ''; this.cargar();
  }
  limpiar() { this.formulario = {}; this.editId = null; this.items = [{ productoId: null, cantidad: 1 }]; }
  cargar() {
    const ruta = this.actual.ruta;
    this.http.get<Record<string, unknown>[]>(this.api + '/' + ruta).subscribe({
      next: rows => { if (this.actual.ruta === ruta) this.datos = rows; this.cambios.markForCheck(); },
      error: e => { if (this.actual.ruta === ruta) this.error = this.detalleError(e); this.cambios.markForCheck(); },
    });
  }
  editar(row: Record<string, unknown>) {
    this.editId = Number(row['id']); this.formulario = { ...row }; this.mensaje = ''; this.error = '';
  }
  agregarItem() { this.items.push({ productoId: null, cantidad: 1 }); }
  quitarItem(i: number) { if (this.items.length > 1) this.items.splice(i, 1); }
  guardar() {
    this.error = ''; this.mensaje = '';
    const url = this.api + '/' + this.actual.ruta;
    const body = { ...this.formulario } as Record<string, any>;
    for (const c of this.actual.campos) {
      if (c.type === 'number' && body[c.key] != null) body[c.key] = Number(body[c.key]);
    }
    if (this.actual.modo === 'transaccion') body['items'] = this.items.map(x => ({
      productoId: Number(x.productoId), cantidad: Number(x.cantidad)
    }));
    const request = this.editId !== null ? this.http.put(url + '/' + this.editId, body)
      : this.http.post(this.actual.modo === 'stock' ? url + '/ajustes' : url, body);
    request.subscribe({
      next: () => { this.mensaje = 'Operación guardada'; this.limpiar(); this.cargar(); this.cambios.markForCheck(); },
      error: e => { this.error = this.detalleError(e); this.cambios.markForCheck(); },
    });
  }
  eliminar(id: number) {
    if (!confirm('¿Eliminar el registro ' + id + '?')) return;
    this.http.delete(this.api + '/' + this.actual.ruta + '/' + id).subscribe({
      next: () => { this.mensaje = 'Registro eliminado'; this.error = ''; this.cargar(); this.cambios.markForCheck(); },
      error: e => { this.error = this.detalleError(e); this.cambios.markForCheck(); },
    });
  }
  mostrar(row: Record<string, unknown>) { return JSON.stringify(row, null, 2); }
  private detalleError(e: HttpErrorResponse) {
    return e.error?.message || (e.status === 0 ? 'No se pudo conectar con Gateway.' : 'Error HTTP ' + e.status);
  }
}
