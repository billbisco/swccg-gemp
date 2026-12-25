package com.gempukku.swccgo.cards.set53.light;

import com.gempukku.swccgo.cards.set3.light.Card3_028;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ArtilleryWeaponMayFireByItselfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Revised Hoth
 * Title: Artillery Remote
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * As on the printed card (Card3_028o) the artillery weapon fires by itself, not by the warrior with the remote; but
 * the remote deploys only on your own warrior, as the current card (Card3_028) does.
 */
public class Card53_028 extends Card3_028 {
    public Card53_028() {
        super();
        setGameText("Use 2 Force to deploy on your warrior. Your artillery weapons anywhere on same planet may fire without a warrior present. Also, once during each of your control phases, one of your artillery weapons on same planet may be fired.");
        setTextState(new TextState("3_28", "Revised",
                "Revised Hoth reprint (Decipher, October 1998)",
                LocalDate.of(1998, 10, 1), LocalDate.of(2023, 10, 7)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ArtilleryWeaponMayFireByItselfModifier(self, Filters.and(Filters.your(self), Filters.onSamePlanet(self))));
        return modifiers;
    }
}
