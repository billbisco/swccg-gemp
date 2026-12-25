package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

/** ''Redemption'' */
public class Card_5_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_87"); // Redemption
                    put("medic", "3_1"); // 2-1B (Too-Onebee)
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("tank", "3_32"); // Bacta Tank
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RedemptionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Redemption", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void RedemptionCarriesFourPilotsAndFourPassengers() {
        var scn = GetScenario();
        assertEquals(4, scn.GetLSCard("card").getBlueprint().getPilotCapacity());
        assertEquals(4, scn.GetLSCard("card").getBlueprint().getPassengerCapacity());
    }

    @Test
    public void RedemptionPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
        assertEquals(4, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void RedemptionMedicalDroidsDeployAboardForFree() {
        for (String droid : new String[]{"medic", "threepio"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
            scn.MoveCardsToLSHand(scn.GetLSCard(droid));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(5);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(scn.GetLSCard(droid));
            scn.LSChooseCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            assertTrue(scn.IsAboard(scn.GetLSCard("card"), scn.GetLSCard(droid)));
            assertEquals(force - (droid.equals("medic") ? 0 : 3), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void RedemptionBactaTankPatientDeploysAboardForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("tank"));
        scn.StackCardsOn(scn.GetLSCard("tank"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "'patient'");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("card"), scn.GetLSCard("leia")));
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
