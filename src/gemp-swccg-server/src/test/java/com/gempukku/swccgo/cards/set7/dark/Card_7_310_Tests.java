package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

/** Vengeance */
public class Card_7_310_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "7_310"); // Vengeance
                    put("tie", "1_304"); // TIE Fighter
                    put("avenger", "4_172"); // TIE Avenger
                    put("hutta", "6_168"); // Nal Hutta
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void VengeanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vengeance", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void VengeanceAddsTwoToForfeitOfTIElnsAtSameLocationOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var tie = scn.GetDSCard("tie");
        var avenger = scn.GetDSCard("avenger");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(dsSite, card, tie, avenger);
        assertEquals(2 + 2, scn.GetForfeit(tie));
        assertEquals(2, scn.GetForfeit(avenger));
        scn.MoveCardsToLocation(tatooine, tie);
        assertEquals(2, scn.GetForfeit(tie));
    }

    @Test
    public void VengeanceIsPowerPlusTwoAtNalHuttaOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var hutta = scn.GetDSCard("hutta");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hutta);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(8, scn.GetPower(card));
        assertEquals(2, scn.GetDSAbilityAtLocation(dsSite));
        scn.MoveCardsToLocation(hutta, card);
        assertEquals(8 + 2, scn.GetPower(card));
    }

    @Test
    public void VengeanceHasPrintedCapacities() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        assertEquals(6, card.getBlueprint().getPilotCapacity());
        assertEquals(8, card.getBlueprint().getPassengerCapacity());
        assertEquals(1, card.getBlueprint().getVehicleCapacity());
        assertEquals(6, card.getBlueprint().getStarfighterOrTIECapacity());
    }

    @Test
    public void VengeanceCarriesTIE() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToDSHand(tie);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(tie);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(card, tie));
    }
}
