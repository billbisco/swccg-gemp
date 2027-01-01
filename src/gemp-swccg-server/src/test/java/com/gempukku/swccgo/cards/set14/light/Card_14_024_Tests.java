package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Panaka, Protector Of The Queen */
public class Card_14_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("panaka", "14_24");
                    put("plains", "12_79"); // Battle Plains
                    put("amidala", "14_25"); // Queen Amidala
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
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
    public void PanakaProtectorOfTheQueenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("panaka").getBlueprint();
        
        assertEquals("Panaka, Protector Of The Queen", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PANAKA);
        }});
    }

    @Test
    public void PanakaProtectorOfTheQueenDeploysForFreeToANabooSite() {
        var scn = GetScenario();
        //test1: 4 Force elsewhere
        var panaka = scn.GetLSCard("panaka");
        var plains = scn.GetLSCard("plains");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLSHand(panaka);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(panaka);
        assertTrue(scn.LSHasCardChoiceAvailable(plains));
        assertTrue(scn.LSHasCardChoiceNotAvailable(lstart)); //test1
        scn.LSChooseCard(plains);
        scn.PassAllResponses();
        assertAtLocation(plains, panaka);
        assertEquals(3, scn.GetLSForcePileCount());
    }

    /** A stormtrooper with a blaster battles Amidala and Luke at the site; returns whether the blaster may target Amidala. */
    private boolean MayTargetAmidala(VirtualTableScenario scn, PhysicalCardImpl site) {
        var amidala = scn.GetLSCard("amidala");
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");
        var blaster = scn.GetDSCard("blaster");
        scn.MoveCardsToLocation(site, amidala, luke, storm);
        scn.AttachCardsTo(storm, blaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        return scn.DSHasCardChoiceAvailable(amidala);
    }

    @Test
    public void PanakaProtectorOfTheQueenWithAmidalaAtANabooSiteOpponentMayNotTargetHerWithWeapons() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var plains = scn.GetLSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, panaka);
        assertFalse(MayTargetAmidala(scn, plains));
    }

    @Test
    public void PanakaProtectorOfTheQueenDoesNotProtectAmidalaWhenAtAnotherSiteOrNotOnNaboo() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var plains = scn.GetLSCard("plains");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(lstart, panaka);
        assertTrue(MayTargetAmidala(scn, plains));
    }

    @Test
    public void PanakaProtectorOfTheQueenDoesNotProtectAmidalaAtASiteNotOnNaboo() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, panaka);
        assertTrue(MayTargetAmidala(scn, dstart));
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void PanakaProtectorOfTheQueenIsImmuneToAttritionLessThanFiveOnNabooOnly() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var plains = scn.GetLSCard("plains");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, panaka);
        assertEquals(5, GetImmunity(scn, panaka), scn.epsilon);
        scn.MoveCardsToLocation(dstart, panaka);
        assertEquals(0, GetImmunity(scn, panaka), scn.epsilon);
    }
}
