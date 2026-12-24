package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.cards.set2220.light.Card2220_163;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ChangeCardSubtypeModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 4: Battle Of Hoth
 * Type: Objective
 * Title: Local Uprising / Liberation
 */
public class Card1104_011 extends Card2220_163 {
    public Card1104_011() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_4);
        setGameText("Deploy Hoth system and Main Power Generators. May deploy Echo Base Garrison and/or Maneuvering Flaps. For remainder of game, you may not deploy Hoth Sentry or non-Hoth locations (except Rendezvous Point). T-47 Battle Formation is an Out Of Play Interrupt and immune to Sense. While this side up, during your deploy phase, may deploy an exterior Hoth site or a non-unique Rebel to Hoth from Reserve Deck; reshuffle. Flip this card during your move phase if you control three exterior Hoth sites with T-47s and/or non-unique Rebels. Place out of play if Main Power Generators 'blown away.'");
    }

    @Override
    protected Filter startingGenerators() {
        return Filters.Main_Power_Generators;
    }

    /** "For remainder of game": the starting action adds these too, for when the Objective has left the table. */
    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        return forRemainderOfGame(self);
    }

    static List<Modifier> forRemainderOfGame(PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotPlayModifier(self, Filters.or(Filters.Hoth_Sentry, Filters.and(Filters.location, Filters.not(Filters.Hoth_location), Filters.not(Filters.title(Title.Rendezvous_Point)))), self.getOwner()));
        modifiers.add(new ChangeCardSubtypeModifier(self, Filters.title(Title.T_47_Battle_Formation), CardSubtype.OUT_OF_PLAY));
        modifiers.add(new ImmuneToTitleModifier(self, Filters.title(Title.T_47_Battle_Formation), Title.Sense));
        return modifiers;
    }
}
