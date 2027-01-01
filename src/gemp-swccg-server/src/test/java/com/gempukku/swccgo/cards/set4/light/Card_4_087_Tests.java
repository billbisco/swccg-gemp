package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class Card_4_087_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("swamp", "4_87");
                    put("speeder", "3_69");
                    put("ls_trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("walker", "3_155");
                    put("bantha", "1_307");
                    put("trooper", "1_194");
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
    public void DagobahSwampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("swamp").getBlueprint();

        assertEquals("Dagobah: Swamp", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("At end of your turn, your starships and vehicles here 'sink' to Used Pile.", card.getLocationLightSideGameText());
        assertEquals("At end of your turn, your starships and vehicles here 'sink' to bottom of Lost Pile.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWAMP);
        }});
    }

    @Test
    public void DagobahSwampSinksEachPlayersVehiclesAtEndOfTheirOwnTurn() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");
        var speeder = scn.GetLSCard("speeder");
        var ls_trooper = scn.GetLSCard("ls_trooper");
        var bantha = scn.GetDSCard("bantha");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToLocation(swamp, speeder, ls_trooper, bantha, trooper);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));

        //test1: end of Dark Side's turn: Bantha to the bottom of Lost Pile, Snowspeeder stays
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, bantha); //test1
        assertNotEquals(bantha, scn.GetTopOfDSLostPile()); //test1
        assertAtLocation(swamp, speeder, trooper, ls_trooper); //test1

        //test2: end of Light Side's turn: Snowspeeder to Used Pile
        scn.SkipToPhase(Phase.DRAW);
        assertAtLocation(swamp, speeder); //test2
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, speeder); //test2
        assertAtLocation(swamp, trooper, ls_trooper); //test2
    }
}
