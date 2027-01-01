package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("medic", "3_1");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("tank", "3_32");
                    put("droid", "1_32");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tk", "1_194");
                }},
                20, 20,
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
    public void TwoOneBStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("medic").getBlueprint();

        assertEquals("2-1B (Too-Onebee)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MEDICAL);
        }});
    }

    private VirtualTableScenario LosesInBattle(boolean medicHere, String victim) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(victim), scn.GetLSCard("rebel2"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(medicHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("medic"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard(victim));
        scn.DSPass();
        return scn;
    }

    @Test
    public void TwoOneBMayPlaceYourNonDroidCharacterLostFromSameSiteInUsedPile() {
        var scn = LosesInBattle(true, "rebel");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("medic")));
        scn.LSUseCardAction(scn.GetLSCard("medic"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("rebel"));
    }

    @Test
    public void TwoOneBMayNotSaveDroidsOrCharactersLostElsewhere() {
        var scn = LosesInBattle(true, "droid");
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("medic")));
        scn = LosesInBattle(false, "rebel");
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("medic")));
    }

    @Test
    public void TwoOneBSubtractsTwoFromXOnBactaTank() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("tank"));
        scn.StackCardsOn(scn.GetLSCard("tank"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("medic"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("tank"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
