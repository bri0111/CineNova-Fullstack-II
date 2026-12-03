import React, {useMemo, useState, useEffect} from 'react';
import MapaButacas from '../components/MapaButacas';
import {obtenerAfiche, intentarOtroFormato} from '../utils/afiches';
import {Link, useNavigate, useParams, useSearchParams} from 'react-router-dom';
import {
    ArrowRight,
    ArrowUpRight,
    ArrowLeft,
    SlidersHorizontal,
    Search,
    CheckCircle2,
    XCircle,
    Trash2,
    Minus,
    Plus,
    Ticket,
    Mail,
    MapPin,
    Phone,
    Sparkles,
    Star,
    Clapperboard
} from 'lucide-react';
import {useStore} from '../context/StoreContext';
import {ProductCard, ProductGrid, SectionTitle, Empty, TrustStrip, QuantityControl} from '../components/Shared';
import {createMessage, createOrder, money, cartTotal, api} from '../data/database';

export function Home() {
    const {db} = useStore();
    return <>
        <section className="hero">
            <div className="hero-orbit hero-orbit-one"/>
            <div className="hero-orbit hero-orbit-two"/>
            <div className="container hero-grid">
                <div className="hero-copy">
                    <div className="eyebrow hero-kicker">● BIENVENIDO A CINENOVA</div>
                    <h1>VIVE LA <span>MAGIA DEL CINE.</span></h1>
                    <p>Descubre las mejores películas, explora nuestra cartelera
                        y encuentra tu próxima experiencia cinematográfica.</p>
                    <div className="hero-ctas">
                        <Link className="btn btn-neon btn-lg" to="/productos">
                            VER CARTELERA <ArrowRight size={19}/>
                        </Link>
                        <Link className="hero-plain" to="/ofertas">
                            Ver promociones <ArrowUpRight size={17}/>
                        </Link>
                    </div>
                    <div className="hero-stats">
                        <div><strong>🎬</strong><small>Películas</small></div>
                        <div><strong>🍿</strong><small>Experiencias</small></div>
                        <div><strong>🎟️</strong><small>Entradas demo</small></div>
                    </div>
                </div>
                <div className="hero-visual">
                    <div className="cinema-poster" role="img" aria-label="Afiche decorativo de CineNova, la magia del cine">
                        <div className="cinema-poster-header">
                            <span>CINENOVA PRESENTA</span>
                            <span className="cinema-poster-stars">✦ ✦ ✦</span>
                        </div>
                        <div className="cinema-poster-icon" aria-hidden="true">
                            <Clapperboard size={105} strokeWidth={1.1}/>
                        </div>
                        <div className="cinema-poster-title">
                            <span>UNA EXPERIENCIA INOLVIDABLE</span>
                            <strong>LA MAGIA<br/>DEL CINE</strong>
                            <small>CADA HISTORIA COMIENZA AQUÍ</small>
                        </div>
                        <div className="cinema-poster-footer">
                            <span>GRAN PANTALLA</span><span>SONIDO ENVOLVENTE</span><span>EMOCIÓN</span>
                        </div>
                    </div>
                    <div className="cinema-admit" aria-hidden="true">
                        <span>★ CINENOVA</span>
                        <b>ADMIT ONE</b>
                        <small>TU PRÓXIMA FUNCIÓN</small>
                    </div>
                </div>
            </div>
        </section>
        <TrustStrip/>
        <section className="section-pad">
            <div className="container"><SectionTitle kicker="EXPLORA LA CARTELERA" title="Descubre tu próxima película"
                                                     description="Géneros, historias y experiencias para disfrutar en pantalla grande."/>
                <div className="row g-3">{db.categories.map(c => <div className="col-6 col-md-4 col-lg" key={c.id}><Link
                    to={'/productos?categoria=' + c.id} className="category-tile"><span
                    className="cat-emoji">{c.icon}</span><strong>{c.name}</strong><small>{c.description}</small><ArrowUpRight
                    size={19}/></Link></div>)}</div>
            </div>
        </section>
        <section className="section-pad section-dark">
            <div className="container"><SectionTitle kicker="SELECCIÓN CINENOVA" title="Imperdibles de la semana"
                                                     description="Explora las películas destacadas de CineNova."
                                                     action="Explorar cartelera" href="/productos"/><ProductGrid
                products={db.products.slice(0, 8)}/></div>
        </section>
        <section className="container promo-wrap">
            <div className="promo-banner">
                <div>
                    <div className="eyebrow">PROMOCIONES CINENOVA</div>
                    <h2>TU PRÓXIMA HISTORIA TE ESPERA.</h2><p>Próximamente: funciones especiales y promociones en entradas.</p>
                    <Link className="btn btn-neon" to="/ofertas">VER PROMOCIONES <ArrowRight size={18}/></Link></div>
                <span aria-hidden="true">🎟️</span></div>
        </section>
        <section className="section-pad">
            <div className="container"><SectionTitle kicker="MUNDO CINENOVA" title="Historias detrás de la pantalla"
                                                     action="Leer artículos" href="/blog"/>
                <div className="row g-4">{db.posts.map((post, i) => <div key={post.id} className="col-12 col-lg-4"><Link
                    to={'/blog/' + post.id} className={'blog-tile blog-tile-' + i}>
                    <div className="blog-top"><span>{post.tag}</span><b>↗</b></div>
                    <div className="blog-symbol">{['🎬', '✦', '🍿'][i % 3]}</div>
                    <small>{post.date}</small><h3>{post.title}</h3><p>{post.excerpt}</p></Link></div>)}</div>
            </div>
        </section>
    </>;
}

export function Shop({offers = false}) {
    const {db} = useStore();
    const [params, setParams] = useSearchParams();
    const q = params.get('buscar') || '';
    const category = params.get('categoria') || '';
    const [sort, setSort] = useState('relevancia');
    let items = db.products.filter(p => (!offers || p.oldPrice > p.price) && (!category || p.categoryId === category) && (!q || `${p.name} ${p.description}`.toLowerCase().includes(q.toLowerCase())));
    if (sort === 'precio-asc') items = [...items].sort((a, b) => a.price - b.price);
    if (sort === 'precio-desc') items = [...items].sort((a, b) => b.price - a.price);
    const setField = (key, value) => setParams(current => {
        const next = new URLSearchParams(current);
        if (value) next.set(key, value); else next.delete(key);
        return next;
    });
    return <div className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">CINENOVA / {offers ? 'PROMOCIONES' : 'CARTELERA'}</div>
            <h1>{offers ? 'Promociones' : 'Cartelera de películas'}</h1>
            <p>{offers ? 'Revisa las promociones disponibles.' : 'Descubre los títulos de nuestra cartelera.'}</p>
        </div>
        <div className="filter-bar"><label className="filter-search"><Search size={19}/><input value={q}
                                                                                               onChange={e => setField('buscar', e.target.value)}
                                                                                               placeholder="Buscar películas..."
                                                                                               aria-label="Buscar películas"/></label><label><SlidersHorizontal
            size={18}/><select aria-label="Filtrar por género" value={category}
                               onChange={e => setField('categoria', e.target.value)}>
            <option value="">Todos los géneros</option>
            {db.categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></label><label><select
            aria-label="Ordenar películas" value={sort} onChange={e => setSort(e.target.value)}>
            <option value="relevancia">Más relevantes</option>
            <option value="precio-asc">Menor precio</option>
            <option value="precio-desc">Mayor precio</option>
        </select></label>
            <button className="btn-clear" onClick={() => {
                setParams({});
                setSort('relevancia');
            }}>Limpiar
            </button>
        </div>
        <p className="result-count">{items.length} resultado(s) encontrado(s)</p>{items.length ?
        <ProductGrid products={items}/> :
        <Empty title="No encontramos películas" detail="Cambia el término de búsqueda o el género."/>}</div>;
}

export function Categories() {
    const {db} = useStore();
    return <main className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">ELIGE TU GÉNERO</div>
            <h1>Géneros cinematográficos</h1><p>Explora nuestras películas organizadas por género.</p></div>
        {db.categories.map(c => {
            const products = db.products.filter(p => p.categoryId === c.id);
            return <section className="category-section" key={c.id}><SectionTitle
                kicker={`${c.icon} ${products.length} PELÍCULAS`} title={c.name} description={c.description}
                action="Ver todos" href={'/productos?categoria=' + c.id}/><ProductGrid products={products.slice(0, 4)}/>
            </section>;
        })}</main>;
}

export function ProductDetail() {
    const {id} = useParams();
    const {db, addToCart} = useStore();
    const product = db.products.find(p => p.id === id);
    const [quantity, setQuantity] = useState(1);
    const [added, setAdded] = useState(false);
    const [funciones, setFunciones] = useState([]);
    const [cargandoFunciones, setCargandoFunciones] = useState(true);
    const [errorFunciones, setErrorFunciones] = useState('');
    const [funcionId, setFuncionId] = useState('');
    const [asientosSeleccionados, setAsientosSeleccionados] = useState([]);
    const [reservando, setReservando] = useState(false);
    const [mensajeReserva, setMensajeReserva] = useState('');
    const [reservaPendiente, setReservaPendiente] = useState(null);
    const [metodoPago, setMetodoPago] = useState('tarjeta-demo');
    const [pagando, setPagando] = useState(false);
    const [comprobante, setComprobante] = useState(null);
    const [detalleReserva, setDetalleReserva] = useState(null);
    const [errorReserva, setErrorReserva] = useState('');
    const [actualizacionButacas, setActualizacionButacas] = useState(0);

    useEffect(() => {
        let vigente = true;
        setCargandoFunciones(true);
        setErrorFunciones('');
        setFunciones([]);
        setFuncionId('');
        setAsientosSeleccionados([]);
        setMensajeReserva('');
        setErrorReserva('');
        setReservaPendiente(null);
        setDetalleReserva(null);
        setComprobante(null);
        api('/api/funciones')
            .then(datos => {
                if (!vigente) return;
                const disponibles = (Array.isArray(datos) ? datos : [])
                    .filter(f => f.peliculaId === id && f.activa)
                    .sort((a, b) => `${a.fecha} ${a.hora}`.localeCompare(`${b.fecha} ${b.hora}`));
                setFunciones(disponibles);
                setFuncionId(disponibles[0]?.id || '');
            })
            .catch(err => { if (vigente) setErrorFunciones(err.message || 'No se pudieron consultar las funciones'); })
            .finally(() => { if (vigente) setCargandoFunciones(false); });
        return () => { vigente = false; };
    }, [id]);

    const funcionElegida = funciones.find(f => f.id === funcionId);

    const confirmarReserva = async () => {
        if (!funcionId || !asientosSeleccionados.length || reservando || reservaPendiente) return;
        setReservando(true);
        setMensajeReserva('');
        setErrorReserva('');
        try {
            const reserva = await api('/api/reservas-butacas', {
                method: 'POST',
                body: JSON.stringify({funcionId, asientosIds: asientosSeleccionados})
            });
            setReservaPendiente(reserva);
            setDetalleReserva({funcion: {...funcionElegida}, asientosIds: [...asientosSeleccionados]});
            setComprobante(null);
            setMensajeReserva(`¡Reserva creada! Código: ${reserva.id}. Estado: pendiente de pago.`);
            setAsientosSeleccionados([]);
        } catch (err) {
            setErrorReserva(err.message || 'No se pudo realizar la reserva');
        } finally {
            setActualizacionButacas(n => n + 1);
            setReservando(false);
        }
    };

    if (!product) return <div className="container section-pad"><Empty title="Película no encontrada"/></div>;
    return <div className="container section-pad">
        <Link className="back-link" to="/productos"><ArrowLeft size={17}/> Volver a la cartelera</Link>
        <div className="detail-grid">
            <div className="detail-art" style={{'--art-accent': product.color}}>
                <img src={obtenerAfiche(product)} onError={e => intentarOtroFormato(e, product)} alt={product.name}/>
            </div>
            <div className="detail-info">
                <div className="eyebrow">{db.categories.find(c => c.id === product.categoryId)?.name?.toUpperCase() || 'CINE'}</div>
                <h1>{product.name}</h1>
                <p className="detail-rating"><Star size={17} fill="currentColor"/> 4.8 <span>· Valoración ficticia para demostración</span></p>
                <div className="detail-price">{money(product.price)} {product.oldPrice > product.price && <s>{money(product.oldPrice)}</s>}</div>
                <p className="detail-description">{product.description}</p>
                <p className="stock-note">● {product.stock > 0 ? `${product.stock} entradas de demostración disponibles` : 'Sin disponibilidad'}</p>
                

                <section className="mt-4" aria-label="Reserva de butacas">
                    <h3 className="mb-3">Funciones disponibles</h3>
                    {cargandoFunciones && <p>Consultando funciones...</p>}
                    {errorFunciones && <p className="alert alert-danger" role="alert">{errorFunciones}</p>}
                    {!cargandoFunciones && !errorFunciones && funciones.length === 0 &&
                        <p className="alert alert-info">No hay funciones activas registradas para esta película.</p>}
                    {funciones.length > 0 && <>
                        <label className="form-label" htmlFor="funcion-cinenova">Selecciona fecha y horario</label>
                        <select
                            id="funcion-cinenova"
                            className="form-select mb-3"
                            value={funcionId}
                            disabled={Boolean(reservaPendiente) || pagando}
                            onChange={e => {
                                setFuncionId(e.target.value);
                                setAsientosSeleccionados([]);
                                setMensajeReserva('');
                                setErrorReserva('');
                            }}
                        >
                            {funciones.map(f => <option key={f.id} value={f.id}>
                                {f.fecha} · {f.hora} · {money(f.precio)} · Sala {f.salaId}
                            </option>)}
                        </select>
                        {funcionElegida && <>
                            <MapaButacas
                                key={`${funcionId}-${actualizacionButacas}`}
                                funcionId={funcionId}
                                onSeleccionar={setAsientosSeleccionados}
                            />
                            <p className="mt-3">Asientos elegidos: {asientosSeleccionados.length}</p>
                            <p>Total reserva: <strong>{money(funcionElegida.precio * asientosSeleccionados.length)}</strong></p>
                            <button
                                type="button"
                                className="btn btn-neon w-100 mt-2"
                                disabled={asientosSeleccionados.length === 0 || reservando || Boolean(reservaPendiente) || pagando}
                                onClick={confirmarReserva}
                            >{reservando ? 'Reservando...' : 'CONFIRMAR RESERVA'}</button>
                        </>}
                    </>}
                    
                    {reservaPendiente && (
                        <div className="surface-panel mt-4 p-4">
                            <h3>Finalizar compra</h3>

                            <p>
                                Reserva: <strong>{reservaPendiente.id}</strong>
                            </p>

                            <p>
                                Total: <strong>{money(reservaPendiente.total)}</strong>
                            </p>

                            <label className="form-label">
                                Método de pago simulado
                            </label>

                            <select
                                className="form-select mb-3"
                                value={metodoPago}
                                onChange={e => setMetodoPago(e.target.value)}
                            >
                                <option value="tarjeta-demo">
                                    Tarjeta de prueba
                                </option>
                                <option value="transferencia">
                                    Transferencia simulada
                                </option>
                            </select>

                            <button
                                type="button"
                                className="btn btn-neon w-100"
                                disabled={pagando}
                                onClick={async () => {
                                    setPagando(true);
                                    setErrorReserva('');

                                    try {
                                        const pago = await api('/api/pago-simulado', {
                                            method: 'POST',
                                            body: JSON.stringify({
                                                reservaId: reservaPendiente.id,
                                                metodoPago,
                                                simularRechazo: false
                                            })
                                        });

                                        // Guardamos los datos del comprobante antes de cerrar el formulario.
                                        const detalle = detalleReserva;
                                        let asientos = detalle?.asientosIds || [];
                                        try {
                                            const disponibilidad = await api(
                                                `/api/disponibilidad/${encodeURIComponent(reservaPendiente.funcionId)}`
                                            );
                                            if (Array.isArray(disponibilidad)) {
                                                asientos = asientos.map(asientoId => {
                                                    const a = disponibilidad.find(b => b.id === asientoId);
                                                    return a ? `${a.fila}${a.numero}` : asientoId;
                                                });
                                            }
                                        } catch {
                                            // Los IDs también identifican las butacas si falla la consulta.
                                        }
                                        setComprobante({
                                            reservaId: reservaPendiente.id,
                                            pagoId: pago.id,
                                            referencia: pago.referencia,
                                            monto: pago.monto,
                                            metodo: pago.metodoPago,
                                            pelicula: product.name,
                                            funcion: detalle?.funcion,
                                            asientos
                                        });
                                        setReservaPendiente(null);
                                        setDetalleReserva(null);
                                        setMensajeReserva('');
                                    } catch (error) {
                                        setErrorReserva(
                                            error.message || 'No se pudo procesar el pago'
                                        );
                                    } finally {
                                        setPagando(false);
                                    }
                                }}
                            >
                                {pagando ? 'Procesando...' : 'PAGAR ENTRADAS (DEMO)'}
                            </button>
                        </div>
                    )}

                    {comprobante && (
                        <div className="surface-panel mt-4 p-4" role="status">
                            <div className="d-flex align-items-center gap-2 mb-3">
                                <CheckCircle2 size={29} color="#22c55e"/>
                                <h3 className="m-0">¡Compra confirmada!</h3>
                            </div>
                            <p className="text-secondary">Comprobante de entradas · CineNova (demostración)</p>
                            <div className="summary-line"><span>Película</span><strong>{comprobante.pelicula}</strong></div>
                            <div className="summary-line"><span>Reserva</span><strong>{comprobante.reservaId}</strong></div>
                            {comprobante.funcion && <>
                                <div className="summary-line"><span>Fecha y hora</span><strong>{comprobante.funcion.fecha} · {comprobante.funcion.hora}</strong></div>
                                <div className="summary-line"><span>Sala</span><strong>{comprobante.funcion.salaId}</strong></div>
                            </>}
                            <div className="summary-line"><span>Butacas</span><strong>{comprobante.asientos.join(', ')}</strong></div>
                            <div className="summary-line"><span>Pago</span><strong>{comprobante.pagoId}</strong></div>
                            <div className="summary-line"><span>Referencia</span><strong>{comprobante.referencia}</strong></div>
                            <div className="summary-line"><span>Método</span><strong>{comprobante.metodo}</strong></div>
                            <div className="summary-total"><span>Total aprobado</span><strong>{money(comprobante.monto)}</strong></div>
                            <p className="mt-3 mb-3"><strong>Estado: PAGADA</strong> · Sin cobro real.</p>
                            <button type="button" className="btn btn-outline-light w-100" onClick={() => window.print()}>
                                Imprimir comprobante
                            </button>
                        </div>
                    )}

                    {mensajeReserva && <div className="alert alert-success mt-3" role="status">{mensajeReserva}</div>}
                    {errorReserva && <div className="alert alert-danger mt-3" role="alert">{errorReserva}</div>}
                    <small className="d-block mt-3">Las reservas se pagan en esta sección. El carrito clásico es una demostración independiente.</small>
                </section>
                {added && <div role="status" className="alert alert-success mt-3">
                    Película añadida a tu selección. <Link to="/carrito">Ver mi selección</Link>
                </div>}
                <div className="detail-specs">
                    <b>Ficha de película</b>
                    <span>Género: {db.categories.find(c => c.id === product.categoryId)?.name || 'Sin género'}</span>
                    <span>Venta de entradas de demostración</span>
                    <span>Código: {product.id}</span>
                </div>
            </div>
        </div>
    </div>;
}

export function Cart() {
    const {db, cart, updateCart} = useStore();
    const lines = cart.map(item => ({
        ...item,
        product: db.products.find(p => p.id === item.productId)
    })).filter(x => x.product);
    const total = cartTotal(lines, db.products);
    return <main className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">TU SELECCIÓN</div>
            <h1>Mi selección de entradas</h1><p>Revisa las películas elegidas antes de continuar. Este carrito es una demostración independiente de las reservas de butacas.</p></div>
        {!lines.length ? <Empty title="Tu selección está vacía" detail="Elige películas desde nuestra cartelera."/> :
            <div className="checkout-grid">
                <div className="surface-panel">
                    <div className="panel-title">Películas seleccionadas ({lines.length})</div>
                    {lines.map(({product, quantity}) => <div className="cart-row" key={product.id}><img
                            src={obtenerAfiche(product)}
                            onError={e => intentarOtroFormato(e, product)}
                            alt={'Afiche de ' + product.name}
                        />
                        <div className="cart-row-text"><Link
                            to={'/producto/' + product.id}><strong>{product.name}</strong></Link><small>{money(product.price)} c/u</small><QuantityControl
                            value={quantity} max={product.stock} onChange={n => updateCart(product.id, n)}/></div>
                        <div className="cart-row-end"><strong>{money(product.price * quantity)}</strong>
                            <button title="Eliminar" aria-label={`Eliminar ${product.name}`}
                                    onClick={() => updateCart(product.id, 0)}><Trash2 size={17}/></button>
                        </div>
                    </div>)}</div>
                <aside className="surface-panel order-summary">
                    <div className="panel-title">Resumen de entradas (demo)</div>
                    <div className="summary-line"><span>Subtotal</span><b>{money(total)}</b></div>
                    <div className="summary-line"><span>Servicio</span><b>Sin cobro (demo)</b></div>
                    <div className="summary-total"><span>Total</span><b>{money(total)}</b></div>
                    <Link className="btn btn-neon w-100 justify-content-center" to="/checkout">CONTINUAR AL
                        PAGO <ArrowRight size={17}/></Link><small>Simulación académica: no se procesan pagos
                    reales.</small></aside>
            </div>}</main>;
}

export function Checkout() {
    const {db, cart, setCart, session} = useStore();
    const navigate = useNavigate();
    const user = session;
    const [form, setForm] = useState({
        name: user?.name || '',
        email: user?.email || '',
        phone: '',
        address: '',
        city: '',
        region: '',
        notes: ''
    });
    const [method, setMethod] = useState('transferencia');
    const [failure, setFailure] = useState(false);
    const [error, setError] = useState('');
    const lines = cart.map(item => ({
        ...item,
        product: db.products.find(p => p.id === item.productId)
    })).filter(i => i.product);
    const total = cartTotal(lines, db.products);
    const submit = async e => {
        e.preventDefault();
        setError('');
        try {
            const order = await createOrder({
                customer: form,
                items: cart,
                paymentMethod: method,
                simulateFailure: failure
            });
            if (!failure) setCart([]);
            navigate('/resultado/' + (failure ? 'error' : 'exito') + '/' + order.id);
        } catch (e) {
            setError(e.message);
        }
    };
    if (!lines.length) return <div className="container section-pad"><Empty title="No hay películas seleccionadas"/></div>;
    return <main className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">ÚLTIMO PASO</div>
            <h1>Confirmar entradas de demostración</h1><p>Proceso académico simulado: todavía no incluye selección de sala, función ni asiento. No ingreses datos sensibles ni información de pago real.</p></div>
        <form onSubmit={submit} className="checkout-grid">
            <div className="surface-panel">
                <div className="panel-title">Datos del cliente</div>
                <div
                    className="row g-3">{[['name', 'Nombre completo'], ['email', 'Correo electrónico'], ['phone', 'Teléfono'], ['address', 'Dirección de referencia (demo)'], ['city', 'Comuna'], ['region', 'Región']].map(([key, label]) =>
                    <div className="col-12 col-md-6" key={key}><label
                        className="form-label">{label}{key !== 'phone' && key !== 'city' ? ' *' : ''}</label><input
                        className="form-control" type={key === 'email' ? 'email' : 'text'}
                        required={!['phone', 'city'].includes(key)} value={form[key]}
                        onChange={e => setForm({...form, [key]: e.target.value})}/></div>)}
                    <div className="col-12"><label className="form-label">Observaciones (opcional)</label><textarea
                        className="form-control" rows="3" value={form.notes}
                        onChange={e => setForm({...form, notes: e.target.value})}/></div>
                </div>
                <hr/>
                <div className="panel-title">Método de pago simulado</div>
                <div className="payment-methods"><label><input type="radio" checked={method === 'transferencia'}
                                                               onChange={() => setMethod('transferencia')}/> Transferencia
                    (demostración)</label><label><input type="radio" checked={method === 'tarjeta-demo'}
                                                        onChange={() => setMethod('tarjeta-demo')}/> Tarjeta de prueba
                    (sin número real)</label></div>
                <label className="demo-failure"><input type="checkbox" checked={failure}
                                                       onChange={e => setFailure(e.target.checked)}/> Simular rechazo
                    del pago para probar el flujo de error</label>{error &&
                <p role="alert" className="alert alert-danger">{error}</p>}</div>
            <aside className="surface-panel order-summary">
                <div className="panel-title">Tus entradas de demostración</div>
                {lines.map(({product, quantity}) => <div className="summary-line" key={product.id}>
                    <span>{product.name} × {quantity}</span><b>{money(product.price * quantity)}</b></div>)}
                <div className="summary-total"><span>Total</span><b>{money(total)}</b></div>
                <button type="submit" className="btn btn-neon w-100 justify-content-center">SIMULAR PAGO <ArrowRight
                    size={17}/></button>
                <small>Este formulario no realiza transacciones reales.</small></aside>
        </form>
    </main>;
}

export function OrderResult() {
    const {status, id} = useParams();
    const {db} = useStore();
    const [remote, setRemote] = useState(null);
    const [loading, setLoading] = useState(false);
    const order = db.orders.find(o => o.id === id) || remote;
    useEffect(() => {
        if (!order) {
            setLoading(true);
            api(`/api/orders/${encodeURIComponent(id)}`).then(setRemote).catch(() => setRemote(null)).finally(() => setLoading(false));
        }
    }, [id, order]);
    if (loading) return <main className="container section-pad"><Empty title="Consultando pedido..."/></main>;
    if (!order) return <main className="container section-pad"><Empty title="Pedido no encontrado"/></main>;
    const ok = status === 'exito' && order.status !== 'rechazado';
    return <div className="container section-pad">
        <div className={'result-panel ' + (ok ? 'result-success' : 'result-error')}>{ok ? <CheckCircle2 size={64}/> :
            <XCircle size={64}/>}
            <div className="eyebrow">CONFIRMACIÓN DE ENTRADAS (DEMO)</div>
            <h1>{ok ? '¡Selección confirmada!' : 'No se pudo realizar el pago simulado'}</h1>
            <p>Pedido <b>#{order.id}</b> · {ok ? 'Estado: Pagado' : 'Estado: Rechazado'}</p>
            <p>{ok ? 'Tu pedido de entradas de demostración ha sido registrado en el servidor. Este comprobante corresponde al carrito clásico de demostración.' : 'El pago fue rechazado deliberadamente para demostrar el flujo de error. Puedes intentarlo nuevamente.'}</p>
            <div className="result-lines">{order.items.map(p => <div className="summary-line" key={p.productId}>
                <span>{p.name} × {p.quantity}</span><b>{money(p.subtotal)}</b></div>)}
                <div className="summary-total"><span>Total</span><b>{money(order.total)}</b></div>
            </div>
            <div className="d-flex justify-content-center gap-2 flex-wrap mt-4"><Link
                to={ok ? '/productos' : '/checkout'}
                className="btn btn-neon">{ok ? 'Volver a cartelera' : 'Volver a intentar'}</Link>
                <button type="button" className="btn btn-outline-light" onClick={() => window.print()}>Imprimir
                    resumen
                </button>
            </div>
        </div>
    </div>;
}

export function Blog() {
    const {db} = useStore();
    return <main className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">CULTURA CINEMATOGRÁFICA</div>
            <h1>Cineblog</h1><p>Historias, estrenos y curiosidades de nuestro universo cinematográfico.</p></div>
        <div className="row g-4">{db.posts.map((post, i) => <div className="col-md-6 col-lg-4" key={post.id}><Link
            className={'blog-tile blog-tile-' + i} to={'/blog/' + post.id}><span>{post.tag} · {post.date}</span>
            <div className="blog-symbol">{['🎬', '✦', '🍿'][i % 3]}</div>
            <h2>{post.title}</h2><p>{post.excerpt}</p><span className="text-action">Leer artículo <ArrowRight
                size={16}/></span></Link></div>)}</div>
    </main>;
}

export function BlogDetail() {
    const {id} = useParams();
    const {db} = useStore();
    const post = db.posts.find(x => x.id === id);
    if (!post) return <main className="container section-pad"><Empty title="Artículo no encontrado"/></main>;
    return <main className="container section-pad">
        <article className="article-page"><Link className="back-link" to="/blog"><ArrowLeft size={17}/> Volver al
            blog</Link>
            <div className="eyebrow">{post.tag} · {post.date}</div>
            <h1>{post.title}</h1><p className="lead">{post.excerpt}</p>
            <div className="article-illustration">✦</div>
            <p>{post.body}</p></article>
    </main>;
}

export function About() {
    return <>
        <div className="container section-pad">
            <div className="page-header">
                <div className="eyebrow">NUESTRA HISTORIA</div>
                <h1>Pasión por el cine. <span className="text-neon">Historias para compartir.</span></h1><p>CineNova es un proyecto académico que presenta una cartelera de películas y una experiencia de selección de entradas de demostración desarrollada con React y Spring Boot.</p></div>
            <div className="row g-4">
                <div className="col-lg-7">
                    <div className="surface-panel about-panel"><h2>Más que una cartelera</h2><p>Esta versión académica integra un catálogo de películas, selección de entradas simuladas y persistencia de datos. El sistema incluye gestión de salas, funciones, asientos y reservas en H2.</p><p>Los títulos, precios y operaciones son ficticios. No vendemos entradas reales ni procesamos pagos.</p></div>
                </div>
                <div className="col-lg-5">
                    <div className="surface-panel about-panel"><h2>Stack tecnológico</h2>
                        <ul>
                            <li>React y React Router</li>
                            <li>Bootstrap y CSS personalizado</li>
                            <li>Persistencia H2 mediante Spring Boot</li>
                            <li>Pruebas con Jasmine y Karma</li>
                            <li>Git, GitHub y hosting estático</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </>;
}

export function Contact() {
    const [form, setForm] = useState({name: '', email: '', message: ''});
    const [success, setSuccess] = useState(false);
    const [error, setError] = useState('');
    const submit = async e => {
        e.preventDefault();
        try {
            await createMessage(form);
            setSuccess(true);
            setError('');
            setForm({name: '', email: '', message: ''});
        } catch (err) {
            setError(err.message);
        }
    };
    return <main className="container section-pad">
        <div className="page-header">
            <div className="eyebrow">HABLEMOS</div>
            <h1>Contacto</h1><p>Envíanos un mensaje de demostración (se guardará en la base de datos de CineNova).</p>
        </div>
        <div className="row g-4">
            <div className="col-lg-7">
                <form className="surface-panel" onSubmit={submit}>
                    <div className="panel-title">Cuéntanos cómo podemos ayudarte</div>
                    <label className="form-label">Nombre</label><input className="form-control mb-3" required
                                                                       value={form.name} onChange={e => setForm({
                    ...form,
                    name: e.target.value
                })}/><label className="form-label">Correo</label><input className="form-control mb-3" required
                                                                        type="email" value={form.email}
                                                                        onChange={e => setForm({
                                                                            ...form,
                                                                            email: e.target.value
                                                                        })}/><label
                    className="form-label">Mensaje</label><textarea className="form-control mb-3" rows="5" required
                                                                    value={form.message} onChange={e => setForm({
                    ...form,
                    message: e.target.value
                })}/>{error && <div className="alert alert-danger" role="alert">{error}</div>}{success &&
                    <div className="alert alert-success" role="status">Tu mensaje se guardó correctamente en el
                        servidor.</div>}
                    <button className="btn btn-neon" type="submit">Enviar mensaje <ArrowRight size={17}/></button>
                </form>
            </div>
            <div className="col-lg-5">
                <div className="surface-panel contact-info"><Mail/><h3>Correo demostrativo</h3>
                    <p>contacto@cinenova.ejemplo</p><MapPin/><h3>Ubicación</h3><p>Santiago, Chile (proyecto ficticio)</p>
                    <Phone/><h3>Horario</h3><p>Disponible como demo las 24 horas</p></div>
            </div>
        </div>
    </main>;
}
