package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "13_28");
                    put("lando", "5_5");
                    put("luke", "1_19");
                    put("rebellando", "13_27");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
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
    public void LandosNotASystemHesAManStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Lando's Not A System, He's A Man", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl site) {
        var effect = scn.GetLSCard("effect");
        var luke = scn.GetLSCard("luke");
        var bossk = scn.GetDSCard("bossk");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(site, luke, bossk);
        scn.LSActivateForceCheat(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void LandosNotASystemHesAManDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");

        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        assertTrue(effect.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void LandosNotASystemHesAManTargetPresentWithCloudCityLandoIsForfeitZeroForRemainderOfTurnOncePerTurn() {
        var scn = GetScenario();
        //test1: any character present with him
        //test2: forfeit 0; once per turn
        //test3: until end of turn
        var effect = scn.GetLSCard("effect");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando, luke, vader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(effect, "Reset");
        assertTrue(scn.LSHasCardChoicesAvailable(luke, vader)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(bossk));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(vader)); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(effect));
        scn.SkipToDSTurn();
        assertEquals(8, scn.GetForfeit(vader)); //test3
    }

    @Test
    public void LandosNotASystemHesAManCannotTargetCharacterPresentOnlyWithAnotherLando() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var rebellando = scn.GetLSCard("rebellando");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebellando, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(effect));
    }

    @Test
    public void LandosNotASystemHesAManAddsForceUsedToTotalBattleDestinyDuringBattleOnCloudCity() {
        var scn = GetScenario();
        //test1: from 1 to 3 Force
        //test2: 2 + 3
        var effect = scn.GetLSCard("effect");

        Battle(scn, scn.GetLSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(effect, "Add to total battle destiny");
        assertEquals("1", scn.LSGetFirstADParam("min")); //test1
        assertEquals("3", scn.LSGetFirstADParam("max"));
        scn.LSDecided(3);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.PrepareLSDestiny(2);
        scn.DSPass();
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void LandosNotASystemHesAManDoesNotAddToTotalBattleDestinyElsewhere() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");

        Battle(scn, scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(effect));
    }
}
