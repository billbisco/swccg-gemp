package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.actions.WeatherVaneActionBuilder;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.RelocateToWeatherVaneResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Weather Vane (V) (Dark)
 * Text state: o (Original Virtual Set 6 slip (by 12 January 2004); docs/legacy-versions.md "Text states")
 * <p>
 * The owner of a character placed here loses 1 Force.
 */
public class Card1106_049o extends Card1106_049 {
    public Card1106_049o() {
        super();
        setGameText("Deploy on table. Holds one character at a time. Character here lost if new character arrives. Your Force generation is +2 while Cloud City on table. Whenever a character is placed here, that character's owner loses 1 Force. During owner's control phase, they must relocate character here to any Cloud City site (character captured immediately if a bounty hunter on Cloud City). [Immune to Alter]");
        setTextState(new TextState("1106_49", "Printed",
                "Original Virtual Set 6 slip (by 12 January 2004)",
                LocalDate.of(2004, 1, 12), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = withForceLoss(game, effectResult, self, gameTextSourceCardId,
                WeatherVaneActionBuilder.loseEarlierCharacter(game, effectResult, self, gameTextSourceCardId));
        PhysicalCard character = WeatherVaneActionBuilder.characterToRelocate(game, effectResult, self, Phase.CONTROL);
        if (character == null)
            return actions;

        actions = WeatherVaneActionBuilder.capture(game, character, self, gameTextSourceCardId);
        if (actions == null)
            actions = WeatherVaneActionBuilder.relocate(game, character, self, gameTextSourceCardId, Filters.Cloud_City_site, "a Cloud City site");
        return actions;
    }

    /** "Whenever a character is placed here, that character's owner loses 1 Force." */
    private static List<RequiredGameTextTriggerAction> withForceLoss(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId, List<RequiredGameTextTriggerAction> earlier) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        if (earlier != null)
            actions.addAll(earlier);
        if (TriggerConditions.justRelocatedToWeatherVane(game, effectResult, Filters.character)) {
            String owner = ((RelocateToWeatherVaneResult) effectResult).getCard().getOwner();
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
            action.setText("Make " + owner + " lose 1 Force");
            action.appendEffect(
                    new LoseForceEffect(action, owner, 1));
            actions.add(action);
        }
        return actions;
    }
}
