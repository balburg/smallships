package net.minecraftforge.common.extensions;

/**
 * Only for the compiler, never part of the mod.
 *
 * Forge and Small Ships both give an entity a method {@code getParts()} without
 * parameters, one returns an array and the other a list. The game keeps them
 * apart by what they return, Java source can not. So the ships are compiled
 * without seeing the one of Forge, which they inherit all the same.
 */
public interface IForgeEntity {
}
