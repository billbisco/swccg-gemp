package com.gempukku.swccgo.cards.set6.light;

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

public class Card_6_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cavern", "6_82");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("gamorrean", "6_105");
                    put("trooper", "1_194");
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
    public void JabbasPalaceEntranceCavernStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cavern").getBlueprint();

        assertEquals("Jabba's Palace: Entrance Cavern", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void JabbasPalaceEntranceCavernAddsOneToLightSidesForceDrainIfControlled() {
        var scn = GetScenario();
        var cavern = scn.GetLSCard("cavern");
        var han = scn.GetLSCard("han");

        //test1: Light Side drains for two
        //test2: Dark Side drains for its one icon
        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cavern);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal()); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cavern"));
        scn.MoveCardsToLocation(scn.GetLSCard("cavern"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("cavern"));
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void JabbasPalaceEntranceCavernAddsOneToPowerAndForfeitOfGamorreanGuardsHere() {
        var scn = GetScenario();
        var cavern = scn.GetLSCard("cavern");
        var gamorrean = scn.GetDSCard("gamorrean");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: at another Tatooine site; test2: here; test3: other characters here
        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(dsSite, gamorrean);
        assertEquals(4, scn.GetPower(gamorrean)); //test1
        assertEquals(1, scn.GetForfeit(gamorrean)); //test1
        scn.MoveCardsToLocation(cavern, gamorrean, trooper);
        assertEquals(5, scn.GetPower(gamorrean)); //test2
        assertEquals(2, scn.GetForfeit(gamorrean)); //test2
        assertEquals(1, scn.GetPower(trooper)); //test3
        assertEquals(2, scn.GetForfeit(trooper)); //test3
    }
}
