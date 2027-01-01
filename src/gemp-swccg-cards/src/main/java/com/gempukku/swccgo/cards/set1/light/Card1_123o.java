package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ReleaseCaptivesEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Set: Premiere
 * Title: Death Star: Detention Block Control Room
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Death Star: Detention Block Control Room]] and its image (Premiere-L-deathstardetentionblockcontrolroom-decipher-archive.gif); superseded by Decipher's Glossary Supplement errata (29 January 2002).
 * As printed, it releases all captured characters on Death Star, so also captives with an escort; the errata says imprisoned.
 * Otherwise this state plays as the bare card (Card1_123).
 */
public class Card1_123o extends Card1_123 {
    public Card1_123o() {
        super();
        setLocationLightSideGameText("If you control, Force Drain +1 here and all captured characters on Death Star are released.");
        setTextState(new TextState("1_123", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLightSideRequiredAfterTriggers(String playerOnLightSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)) {
            Collection<PhysicalCard> capturedCharacters = Filters.filterActive(game,
                    self, SpotOverride.INCLUDE_CAPTIVE, Filters.and(Filters.captive, Filters.on(Title.Death_Star)));
            if (!capturedCharacters.isEmpty()
                    && GameConditions.controls(game, playerOnLightSideOfLocation, self)) {

                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setSingletonTrigger(true);
                action.setText("Release captured characters");
                action.setActionMsg("Release all captured characters on Death Star");
                // Perform result(s)
                action.appendEffect(
                        new ReleaseCaptivesEffect(action, capturedCharacters));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
