package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_6_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_31");
                    put("chamber", "6_81");
                    put("corellia", "2_61");
                    put("han", "1_11");
                    put("corellian", "2_6");
                    put("luke", "1_19");
                    put("xwing", "1_144");
                }},
                new HashMap<>() {{
                    put("jabba", "1_194");
                }},
                15, 15,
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
    public void PalejoReshadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(1, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertTrue(card.hasLandspeedAttribute());
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PalejoReshadAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(red1));
    }

    @Test
    public void PalejoReshadHelpsYourCorelliansWhileAtAudienceChamberOnly() {
        var scn = GetScenario();
        //test1: Palejo and Han (unique) +1
        //test2: a non-unique Corellian +2
        //test3: Luke unchanged
        //test4: nobody while he is elsewhere
        var palejo = scn.GetLSCard("card");
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");
        var corellian = scn.GetLSCard("corellian");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, han, corellian, luke, palejo);
        assertEquals(3, scn.GetPower(han)); //test4
        assertEquals(1, scn.GetPower(corellian));
        int luke0 = scn.GetPower(luke);
        scn.MoveCardsToLocation(chamber, palejo);
        assertEquals(1 + 1, scn.GetPower(palejo)); //test1
        assertEquals(2 + 1, scn.GetForfeit(palejo));
        assertEquals(3 + 1, scn.GetPower(han));
        assertEquals(6 + 1, scn.GetForfeit(han));
        assertEquals(1 + 2, scn.GetPower(corellian)); //test2
        assertEquals(3 + 2, scn.GetForfeit(corellian));
        assertEquals(luke0, scn.GetPower(luke)); //test3
    }

    @Test
    public void PalejoReshadAddsTwoToYourForceGenerationAtCorellia() {
        var scn = GetScenario();
        //test1: Light Side activates 2 more next turn with him at Audience Chamber
        //test2: Dark Side does not
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        var query = scn.game().getModifiersQuerying();
        float light = query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
        float dark = query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("card"));
        assertEquals(light + 2, query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS), scn.epsilon); //test1
        assertEquals(dark, query.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS), scn.epsilon); //test2
    }
}
