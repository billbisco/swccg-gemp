package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.cards.conditions.OnCloudCityCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Jabba's Palace
 * Title: Pucumir Thryss
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, Pucumir adds to your Force drains at "related sites", so not at the site where he is (a location is not
 * related to itself; Decipher's Glossary 2.0 made it "Cloud City sites").
 */
public class Card6_033o extends Card6_033 {
    public Card6_033o() {
        super();
        setGameText("While on Cloud City, adds 1 to your Force drains at related sites and adds 4 to destiny of your miners drawn for battle destiny. During your deploy phase, may deploy one non-unique Rebel to same Cloud City site from Reserve Deck; reshuffle.");
        setTextState(new TextState("6_33", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition onCloudCity = new OnCloudCityCondition(self);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForceDrainModifier(self, Filters.relatedSite(self), onCloudCity, 1, self.getOwner()));
        modifiers.add(new DestinyWhenDrawnForBattleDestinyModifier(self, Filters.and(Filters.your(self), Filters.miner), onCloudCity, 4));
        return modifiers;
    }
}
