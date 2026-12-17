# Fase 1: material, lanzasierras y mina

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Element 74 jugable en la 1.21.1 con el wolframio, el lanzasierras, la mina adhesiva y su combo.

**Architecture:** Módulo `common` con todo el juego. `fabric` y `neoforge` solo registran. El servidor decide daño, munición y límites.

**Tech Stack:** Java 21, Minecraft 1.21.1 (nombres de Mojang), Fabric Loom, ModDevGradle, GameTest.

**Spec:** `docs/superpowers/specs/2026-12-17-element-74-design.md`

## Global Constraints
- Id `element74`, paquete `com.dougg865.element74`. Sin dependencias aparte de Fabric API.
- `common` no importa nada de Fabric ni de NeoForge.
- Textos en español e inglés.
- La compilación y las pruebas corren en GitHub Actions en los dos cargadores.

## Review Focus
- Disco que choca en una esquina: rebota en las dos caras y no atraviesa bloques.
- Mina cuyo mob portador muere: cae y sigue activa.
- Dueño desconectado con minas puestas: caen como objetos.
- Discos de otro jugador cerca de tu mina: no los atrae.
- Disparo en creativo: no da discos gratis al recogerlos.

## Tareas
- [ ] **1. Base:** Gradle, registro común, metadatos de los dos cargadores y compilación en Actions.
- [ ] **2. Material:** mena, bloque, piezas, recetas, botín, etiquetas, generación. Prueba: `recipesLoad`, `oreDropsRaw`.
- [ ] **3. Disco:** `SawDiscEntity` (modos FLYING, STUCK, ORBIT). Pruebas: `discBounces`, `discPierces`, `discSticksAfterLastBounce`.
- [ ] **4. Lanzasierras:** disparo, límite de 5, sierra en mano, pose.
- [ ] **5. Mina:** `StickyMineEntity`, `MineManager.detonateAll`. Pruebas: `mineSticksToWall`, `mineExplosionKeepsBlocks`, `fourthMineDropsOldest`.
- [ ] **6. Combo:** órbita y salida al detonar. Pruebas: `discOrbitsOwnMine`, `discIgnoresOtherMine`, `detonationFlingsDiscs`.
- [ ] **7. Revisión visual** en un cliente real: modelos en mano, inventario, pose y órbita.
