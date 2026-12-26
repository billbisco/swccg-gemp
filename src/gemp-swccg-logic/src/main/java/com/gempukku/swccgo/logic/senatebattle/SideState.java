package com.gempukku.swccgo.logic.senatebattle;

/**
 * How a side stood when an event was over.
 *
 * @param damage       the score so far; less is better
 * @param force        cards in the Force Pile
 * @param politics     total politics at the Senate, with those who have crossed to this side
 * @param ability      total ability, likewise
 * @param destiny      battle destiny drawn so far
 * @param attrition    attrition still to satisfy
 * @param battleDamage battle damage still to satisfy
 * @param draws        how many battle destinies the side draws in this battle
 */
public record SideState(int damage, int force, int politics, int ability, int destiny, int attrition, int battleDamage, int draws) {
}
