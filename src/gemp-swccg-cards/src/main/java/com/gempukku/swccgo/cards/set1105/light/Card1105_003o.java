package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.conditions.ArmedWithCondition;
import com.gempukku.swccgo.cards.conditions.PresentAtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.FiresForFreeModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Bron Burs (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * A blaster rifle also deploys free on him, and any weapon gives the immunity.
 */
public class Card1105_003o extends Card1105_003 {
    public Card1105_003o() {
        super();
        setGameText("Where present, cancels Dark side site game text (except docking bay transit). Blaster rifle is a 'matching weapon' for Bron and deploys and fires for free. Draws one battle destiny if unable to otherwise. Immune to attrition < 4 while armed with a weapon.");
        setTextState(new TextState("1105_3", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String opponent = game.getOpponent(self.getOwner());
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, 1));
        modifiers.add(new CancelsGameTextOnSideOfLocationModifier(self, Filters.sameSite(self),
                new PresentAtCondition(self, Filters.and(Filters.site, Filters.not(Filters.docking_bay))), opponent));
        modifiers.add(new FiresForFreeModifier(self, Filters.and(Filters.blaster_rifle, Filters.attachedTo(self))));
        modifiers.add(new DeploysFreeToTargetModifier(self, Filters.and(Filters.your(self), Filters.blaster_rifle), self));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, new ArmedWithCondition(self, Filters.weapon), 4));
        return modifiers;
    }
}
