package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.AbstractCapitalStarship;
import com.gempukku.swccgo.cards.AbstractPermanentAboard;
import com.gempukku.swccgo.cards.AbstractPermanentPilot;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployWithoutPresenceOrForceIconsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tantive IV (V)
 * Text state: o (Original Virtual Set 7 slip (16 July 2004); docs/legacy-versions.md "Text states")
 * <p>
 * Deploy cost is the number of Dark side icons at the system; carries 3 passengers.
 */
public class Card1107_009o extends AbstractCapitalStarship {
    public Card1107_009o() {
        super(Side.LIGHT, 1, 4, 5, 4, null, 3, 7, Title.Tantive_IV, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_7, Rarity.V);
        setVirtualSuffix(true);
        setLore("Royal House of Alderaan consular ship. Used by Princess Leia for Imperial Senate business (and secret Rebel espionage). Captured by the Devastator over Tatooine.");
        setGameText("* = number of Dark side icons present when deployed. May be deployed to any system, and adds one Dark side and one Light side icon to Dark side systems where present. May add 3 pilots and 3 passengers. Permanent pilot provides ability of 2. [Ship-docking]");
        addIcons(Icon.A_NEW_HOPE, Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK);
        addModelType(ModelType.CORELLIAN_CORVETTE);
        addPersona(Persona.TANTIVE_IV);
        setPilotCapacity(3);
        setPassengerCapacity(3);
        setTextState(new TextState("1107_9", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployWithoutPresenceOrForceIconsModifier(self));
        modifiers.add(new DefinedByGameTextDeployCostToTargetModifier(self, new BaseEvaluator() {
            @Override
            public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard location) {
                return modifiersQuerying.getForceIconCount(gameState, self, location, Icon.DARK_FORCE);
            }
        }, Filters.system));
        return modifiers;
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        return Collections.singletonList(new AbstractPermanentPilot(2) {});
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new IconModifier(self, Filters.and(Filters.sameLocation(self), Filters.opponents(self), Filters.system), Icon.LIGHT_FORCE, 1));
        modifiers.add(new IconModifier(self, Filters.and(Filters.sameLocation(self), Filters.opponents(self), Filters.system), Icon.DARK_FORCE, 1));
        return modifiers;
    }
}
