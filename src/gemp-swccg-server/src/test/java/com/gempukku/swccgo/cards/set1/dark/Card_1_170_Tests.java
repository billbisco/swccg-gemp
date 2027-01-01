package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_170_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("trooper", "1_170");
                    put("corridor", "1_283");
                    put("wellGuarded", "221_2");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DeathStarTrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trooper").getBlueprint();

        assertEquals("Death Star Trooper", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        // guard: "augmented security personnel guarding Princess Leia"
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_STAR_TROOPER);
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void DeathStarTrooperDeploysOnlyOnDeathStarAndIsWeakerElsewhere() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(trooper));

        scn.MoveLocationToTable(corridor);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        assertFalse(scn.DSHasCardChoiceAvailable(other));
        if (scn.DSHasCardChoiceAvailable(corridor)) scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertEquals(corridor, trooper.getAtLocation());
        assertEquals(2, scn.GetPower(trooper), scn.epsilon);
        scn.MoveCardsToLocation(other, trooper);
        assertEquals(1, scn.GetPower(trooper), scn.epsilon);
    }

    @Test
    public void DeathStarTrooperIsAGuardForWellGuarded() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        assertEquals(3, scn.GetForfeit(trooper), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wellGuarded"));
        assertEquals(4, scn.GetForfeit(trooper), scn.epsilon);
    }
}
