# Element 74: diseño

**Estado:** pendiente de aprobación.
Lo marcado con (P) es propuesta de Claude, aún sin confirmar. Todos los números son de partida y se ajustan jugando.

## Intención

Un mod de objetos y armas tecnológicos unidos por un mismo material, el wolframio. Cada objeto tiene su mecánica y funciona solo, pero al combinarlos pasan cosas que el jugador no espera. La mina que atrae los discos de sierra es el ejemplo a seguir.

**Objetivos**
- Siete objetos con mecánicas distintas entre sí.
- Que se entiendan sin leer una guía.
- Combos que salgan de juntar objetos, sin recetas ni menús.

**Fuera del mod**
- Dimensiones, mobs y estructuras nuevas.
- Calor, baterías, cables o barras de energía que vigilar.
- Una regla común obligatoria: lo que une a los objetos es el material.

**Sería un fracaso si** pareciera "otro mineral con espada y pico", o si un solo objeto hiciera inútiles a los demás.

## Material y fabricación (P)

- **Mena de wolframio:** solo en pizarra profunda, entre Y -64 e Y 0, en vetas de 3 a 5. Exige pico de diamante o mejor. Le afecta Fortuna.
- **Metal en bruto**, que se funde en **lingote**. 9 lingotes hacen un bloque y 1 lingote son 9 pepitas.

| Pieza | Receta |
|---|---|
| Placa | 2 lingotes en vertical |
| Engranaje | 4 pepitas en cruz alrededor de 1 lingote |
| Núcleo de energía | 1 polvo de blaze rodeado de 4 fragmentos de amatista en cruz y 4 pepitas en las esquinas |
| Clavos (x16) | 1 pepita sobre 1 lingote |
| Disco de sierra (x2) | 4 placas en cruz alrededor de 1 engranaje |

| Objeto | Ingredientes |
|---|---|
| Pistola de clavos | 3 placas, 1 engranaje, 1 lingote de cobre |
| Lanzasierras | 4 placas, 2 engranajes, 1 núcleo, 1 lingote de cobre |
| Mina adhesiva (x2) | 1 placa, 1 bola de slime, 1 pólvora, 1 lingote de cobre |
| Guantelete | 4 placas, 1 engranaje, 1 pistón, 1 cuero |
| Emisor de escudo | 4 placas, 1 núcleo, 4 lingotes de cobre |
| Mochila propulsora | 4 placas, 2 núcleos, 2 cueros, 1 engranaje |
| Dron | 2 placas, 4 engranajes, 1 núcleo, 1 ojo de ender |

Lanzasierras, pistola, guantelete y mochila tienen durabilidad y se reparan con lingotes en el yunque. Las recetas aparecen en el libro de recetas.

## Los objetos

### Lanzasierras
- **Clic derecho:** dispara un disco del inventario, recto y sin caída. 1 s entre disparos.
- **Atraviesa enemigos:** 6 de daño (3 corazones) por pasada. No repite sobre el mismo enemigo hasta pasados 0,5 s.
- **Rebota 5 veces** en cualquier superficie. Al siguiente choque queda clavado en el bloque y se recoge al pasar por encima.
- **Mantener clic izquierdo:** el disco gira sin salir y hace 2 de daño cada 0,5 s a lo que haya a 2,5 bloques delante. No gasta disco, sí durabilidad. Necesita al menos un disco.
- **Límites:** 5 discos en el aire por jugador; con 5 no dispara. Un disco en vuelo caduca a los 10 s y cae como objeto.
- **Daño propio:** tus discos te hacen la mitad, y no en los primeros 0,5 s (P).

### Mina adhesiva
- **Clic derecho:** la lanza. Se pega a bloques (cualquier cara) y a mobs. A jugadores solo si el PvP está activado.
- **Agachado + clic derecho con una mina en la mano:** detona todas las tuyas (P). Si no te quedan minas, la tecla configurable "Detonar" hace lo mismo.
- **Explosión:** radio 4, hasta 14 de daño que baja con la distancia. No rompe bloques ni destruye objetos del suelo.
- **Máximo 3 activas por jugador.** Al poner la cuarta, la más antigua se desactiva y cae como objeto.
- Se recoge con clic derecho y la mano vacía. Solo su dueño puede hacerlo.
- Si muere el mob que la lleva, cae al suelo y sigue activa. Si su dueño se desconecta, cae como objeto.

### Pistola de clavos
- **Mantener clic derecho:** 4 clavos por segundo, 3 de daño cada uno, con caída leve.
- **Tres clavos en menos de 3 s dejan clavado al enemigo 2 s:** no se mueve, pero puede atacar a quien tenga al lado.
- Después es inmune a quedar clavado durante 4 s. Los jefes (wither, dragón, warden) nunca se clavan.
- Los clavos que fallan se recogen del suelo. Los que aciertan se pierden.

### Guantelete hidráulico
- **Mantener clic derecho:** carga hasta 1 s y golpea al soltar. De 4 a 10 de daño, y empuje según la carga.
- **Contra la pared:** si el enemigo choca con un bloque mientras vuela, recibe 6 más.
- **Bolos:** si choca con otro mob, los dos reciben 4 y el segundo sale empujado.
- Recarga de 1,5 s. Con clic izquierdo pega como una espada de piedra.

### Emisor de escudo
- **Clic derecho en el suelo:** lo coloca y abre una bola de energía de 4 bloques de radio durante 10 s.
- Para los proyectiles y explosiones que vienen de fuera. Desde dentro, tus disparos salen, incluidos los discos.
- **Tus minas dentro de tu escudo:** la explosión no te daña a ti ni a los jugadores que estén dentro, y sale hacia fuera como tus disparos. Puedes detonar a tus pies.
- Los jugadores entran y salen. A los mobs hostiles los empuja fuera al abrirse y no los deja entrar.
- Aguanta 60 de daño; si se agota, se rompe antes de tiempo. La opacidad baja con el daño.
- Al terminar, el emisor vuelve al inventario (o cae al suelo) y tarda 45 s en poder usarse. Uno activo por jugador.

### Mochila propulsora
- Se lleva en la ranura del peto, sin armadura (P).
- **Salto en el aire:** impulso hacia donde te mueves y hacia arriba. Tres impulsos, que se recuperan al tocar el suelo. Los que quedan se ven en la propia mochila, sin barra en pantalla.
- **Mantener salto al caer:** planea y anula el daño de caída mientras lo mantengas.
- No funciona con élitros, que ocupan la misma ranura.

### Dron
- **Clic derecho:** lo despliega y te sigue. **Agachado + clic derecho sobre él:** vuelve al inventario.
- Recoge objetos del suelo a 8 bloques y te los trae. Si no te caben, los deja donde están. Ignora lo que acabas de tirar durante 5 s.
- **Clic derecho sobre él con una mina:** se la engancha. **Clic derecho con la mano vacía mirando a un punto** (hasta 32 bloques): vuela allí, la suelta y vuelve (P).
- Tiene 20 de vida. Si lo destruyen, cae como objeto averiado y se arregla con 1 placa.
- Si te alejas más de 32 bloques o cambias de dimensión, se teletransporta contigo. Uno por jugador.

## Combos

| Combo | Qué pasa |
|---|---|
| Mina + discos | Los discos a 6 bloques de una mina tuya van hacia ella y orbitan 5 s a 2,5 bloques, con 2 de daño cada 0,5 s. Luego caen como objetos |
| Mina con discos + detonar | Los discos salen despedidos en todas direcciones con 2 rebotes |
| Mina pegada a un mob + discos | Igual, pero la trituradora se mueve con él |
| Guantelete + mina | Pegas la mina, lo lanzas contra su grupo y detonas |
| Dron + mina | Reparto a distancia |
| Escudo + mina | Detonas a tus pies: los de dentro, a salvo; los de fuera se la comen |
| Clavos + lo que sea | El enemigo no puede escapar |

Solo interactúan las cosas del mismo jugador, para que nadie te robe los discos con su mina.

## Aspecto y poses

- Los siete objetos usan su modelo 3D también en el inventario. Los materiales, icono 2D.
- Texturas y modelos en `art/assets/element74`. Los nombres de archivo se revisan al pasarlos al mod.

| Objeto | Pose |
|---|---|
| Lanzasierras | Dos manos, a la cadera, con retroceso fuerte |
| Pistola de clavos | Una mano, brazo estirado, retroceso corto |
| Guantelete | Cubre la mano; puño atrás al cargar, golpe al soltar |
| Mina | En la palma, gesto de lanzar |
| Emisor | En la palma, gesto de colocar |
| Mochila | En la espalda, con llama en las boquillas al impulsarse |
| Dron | En la palma; desplegado, giran las hélices |

Cada pose se hace en primera y tercera persona, y los demás jugadores la ven. Debe funcionar con la mano izquierda.

**Sonido (P):** la primera versión usa sonidos de vanilla combinados. Los propios vendrán después.

## Enfoques técnicos

| Enfoque | Contrapartida |
|---|---|
| **Versiones clave, desde la 1.21.1 (elegido)** | Las intermedias quedan fuera al principio |
| Las 18 versiones entre la 1.20.1 y la 1.21.11 | Cada arreglo se prueba 18 veces por cargador |
| Solo 1.21.11 y luego hacia atrás | Deja para el final la 1.20.1, la más distinta |

Se elige el primero porque la 1.21.1 está en medio del rango y permite afinar el juego antes de adaptarlo.

- **Cargadores:** Fabric y NeoForge, con un módulo común y una capa fina para cada uno. En la 1.20.1, Fabric y Forge.
- **Orden:** 1.21.1, luego 1.21.11, luego 1.20.1.
- **Id del mod:** `element74`. Paquete: `com.dougg865.element74` (P).
- **Sin dependencias** aparte de Fabric API (P).
- **El servidor decide** daño, munición, límites y recargas. El cliente solo dibuja.
- **Configuración del servidor (P):** daños, límites por jugador, daño propio de los discos y generación de la mena.
- **Idiomas:** español e inglés.

## Orden de construcción

1. Base del proyecto, material, mena, piezas y recetas.
2. Lanzasierras y mina, con su combo. Es el corazón del mod: si esto no es divertido, se replantea antes de seguir.
3. Pistola de clavos y guantelete.
4. Emisor y mochila.
5. Dron.
6. Ajuste general y paso a las otras versiones.

## Cuándo está listo un objeto

- Funciona en Fabric y en NeoForge, en un jugador y en servidor dedicado.
- Dos jugadores a la vez se ven las poses y los efectos.
- Sus límites y combos tienen prueba automática cuando se puede.
- No deja entidades perdidas al desconectarse, morir o cambiar de dimensión.

## Riesgos

- **Mochila y escudo en servidores con mucho lag:** el movimiento lo calcula el cliente y el servidor lo valida.
- **Poses con otros mods de animaciones:** pueden chocar. Se tocan solo los brazos.
- **Parecido con los "Throwing Disc":** existen mods que recrean uno que, según sus autores, llegará a vanilla. Nos diferencia disparar varios discos y la órbita de la mina.
- **Arte:** los materiales derivan de texturas de Mojang. Hay que revisar sus normas antes de publicar.
