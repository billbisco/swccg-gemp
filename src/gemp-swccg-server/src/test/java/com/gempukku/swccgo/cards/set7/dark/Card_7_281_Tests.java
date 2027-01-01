package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_281_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("card", "7_281");
                    put("jawa", "1_182");
                    put("tusken", "1_196");
                    put("vader", "1_168");
                    put("sandwhirl", "6_148");
                    put("hoth", "3_143");
                    put("dantooine", "1_282");
                }},
                15, 15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("3_143"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DesertStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DESERT);
        }});
    }

    @Test
    public void DesertMayNotDeployToHothOrBespin() {
        var scn = GetScenario();
        //test1: only Hoth and Bespin on table
        //test2: with Tatooine there too it deploys
        var desert = scn.GetDSCard("card");
        var hoth = scn.GetDSCard("hoth");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToDSHand(desert);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(desert)); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveLocationToTable(cantina);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(desert);
        scn.PassAllResponses();
        assertTrue(scn.IsAdjacentTo(desert, cantina)); //test2
    }

    /** Deploys Desert while the only system on table it may be part of is the given one. */
    private void DSDeployDesertAt(VirtualTableScenario scn, PhysicalCardImpl location) {
        var desert = scn.GetDSCard("card");
        scn.MoveLocationToTable(location);
        scn.MoveCardsToDSHand(desert);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(desert);
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void DesertLetsYourJawasAndTuskenRaidersDeployHereOffTatooine() {
        var scn = GetScenario();
        //test1: this Desert is on Dantooine, where neither may normally deploy
        var desert = scn.GetDSCard("card");
        var jawa = scn.GetDSCard("jawa");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();
        scn.MoveCardsToDSHand(jawa, tusken);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(tusken));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        DSDeployDesertAt(scn, scn.GetDSCard("dantooine"));
        scn.DSDeployCardAndPassResponses(tusken, desert);
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(jawa, desert);
        assertAtLocation(desert, tusken, jawa); //test1
    }

    @Test
    public void DesertMakesEachOpponentsBattleDestinyDrawOneLess() {
        var scn = GetScenario();
        //test1: Light Side draws 4 and has 3
        //test2: Dark Side draws 4, to which only Vader's +1 applies
        var desert = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        DSDeployDesertAt(scn, scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(desert, luke, vader);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(4);
        scn.DSInitiateBattle(desert);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny()); //test1
        assertEquals(5, scn.GetDSTotalDestiny()); //test2
    }

    private boolean SandwhirlMayMoveAtDesertPartOf(PhysicalCardImpl location, VirtualTableScenario scn) {
        var sandwhirl = scn.GetDSCard("sandwhirl");
        DSDeployDesertAt(scn, location);
        scn.AttachCardsTo(scn.GetDSCard("card"), sandwhirl);
        sandwhirl.setMovementDirection(MovementDirection.LEFT);
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.DSCardActionAvailable(sandwhirl);
    }

    @Test
    public void DesertLetsSandwhirlHereMoveOnlyIfOnTatooine() {
        //test1: on Tatooine, next to the Cantina, it may move
        //test2: on Dantooine, next to another site there, it may not
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(SandwhirlMayMoveAtDesertPartOf(scn.GetLSCard("cantina"), scn)); //test1

        var scn2 = GetScenario();
        scn2.StartGame();
        assertFalse(SandwhirlMayMoveAtDesertPartOf(scn2.GetDSCard("dantooine"), scn2)); //test2
    }
}
