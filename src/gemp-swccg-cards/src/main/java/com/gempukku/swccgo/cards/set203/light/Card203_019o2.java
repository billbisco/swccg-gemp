package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_19o2 (docs/legacy-versions.md "Text states")
 * <p>
 * Diplomatic Mission To Alderaan with the errata of 25 September 2017: does not stop you from deploying Strike Planning or
 * Admiral's Orders; your Force drains at Tatooine system are only -1.
 */
public class Card203_019o2 extends Card203_019 {
    public Card203_019o2() {
        setGameText("Deploy Tatooine system (with Tantive IV, non-[Reflections II] R2-D2, and Stolen Data Tapes there) and Dune Sea. For remainder of game, you may not deploy Sandwhirl or [Episode I] Jedi. While this side up, your Force drains at Tatooine system are -1. Once per turn, may [download] Alderaan or a Tatooine battleground site. Until the start of your first turn, Tantive IV may be forfeited to cancel all remaining battle damage. Flip this card if Stolen Data Tapes 'delivered' and Rebels control two battlegrounds (a site and a system).");
        setTextState(new TextState("203_19", "PC-E2",
                "Players Committee Rules Team, Appendix A, 25 September 2017; PC card images uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2017, 9, 25), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployModifier(self, Filters.or(Filters.Sandwhirl, Filters.and(Icon.EPISODE_I, Filters.Jedi)), playerId), null));
        return action;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceDrainModifier(self, Filters.Tatooine_system, -1, self.getOwner()));
        return modifiers;
    }
}
