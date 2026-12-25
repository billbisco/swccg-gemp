package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ArtilleryWeaponMayFireByItselfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Type: Device
 * Title: Artillery Remote
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the artillery weapon fires by itself: the warrior with the remote does not fire it, so he may also fire a
 * weapon of his own in the same battle and does not limit how many artillery weapons fire. (The 2023 errata makes that
 * warrior fire the artillery weapon.) It also deploys on any warrior, so on opponent's too.
 */
public class Card3_028o extends Card3_028 {
    public Card3_028o() {
        super();
        setGameText("Use 2 Force to deploy on any warrior. Your artillery weapons anywhere on same planet may fire without a warrior present. Also, once each turn during your control phase, one of your artillery weapons on same planet may be fired (at normal use of the Force).");
        setTextState(new TextState("3_28", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(2023, 10, 7)));
    }

    @Override
    public boolean canBeDeployedOnOpponentsCharacter() {
        return true;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.warrior;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ArtilleryWeaponMayFireByItselfModifier(self, Filters.and(Filters.your(self), Filters.onSamePlanet(self))));
        return modifiers;
    }
}
