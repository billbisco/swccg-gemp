package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_219_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("thunderflare", "219_22");
                    put("khurgee", "2_83");
                    put("tatooine", "1_289");
                    put("hoth", "3_143");
                    put("deathStar", "9_142");
                    put("endor", "8_157");
                    put("walker", "8_171");
                    put("fighter", "1_304");
                }},
                20,
                20,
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
    public void ThunderflareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thunderflare").getBlueprint();

        assertEquals("Thunderflare", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_19);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        }});
    }

    @Test
    public void ThunderflareCarriesPilotsPassengersAndTIEsButNoVehicles() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        var card = thunderflare.getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getVehicleCapacity());
    }

    @Test
    public void ThunderflareVehicleMayNotDeployAboard() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        var tatooine = scn.GetDSCard("tatooine");
        var walker = scn.GetDSCard("walker");
        var fighter = scn.GetDSCard("fighter");

        //test1: a TIE may board; test2: a vehicle may not
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, thunderflare);
        scn.MoveCardsToDSHand(walker, fighter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(fighter);
        assertTrue(scn.DSHasCardChoiceAvailable(thunderflare)); //test1
        scn.DSChooseCard(thunderflare);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(walker);
        assertTrue(scn.DSHasCardChoiceNotAvailable(thunderflare)); //test2
    }

    @Test
    public void ThunderflarePowerArmorAndHyperspeedPlusTwoWhileKhurgeeAboard() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        var khurgee = scn.GetDSCard("khurgee");
        var tatooine = scn.GetDSCard("tatooine");

        //test1: without; test2: Khurgee aboard as passenger; permanent pilot of ability 2
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, thunderflare);
        assertEquals(9, scn.GetPower(thunderflare)); //test1
        assertEquals(2, scn.GetDSAbilityAtLocation(tatooine)); //test1
        scn.BoardAsPassenger(thunderflare, khurgee);
        assertEquals(11, scn.GetPower(thunderflare)); //test2
        assertEquals(8, scn.GetArmor(thunderflare)); //test2
        assertEquals(4, scn.GetHyperspeed(thunderflare)); //test2
    }

    private int MoveCost(boolean deathStarOnTable) {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        if (deathStarOnTable) {
            scn.MoveLocationToTable(scn.GetDSCard("endor"));
            scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        }
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), thunderflare);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(thunderflare, scn.GetDSCard("hoth"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("hoth"), thunderflare);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ThunderflareMovesForFreeWhileDeathStarIIOnTable() {
        assertEquals(1, MoveCost(false));
        assertEquals(0, MoveCost(true));
    }
}
