package com.gempukku.swccgo.cards.set215.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Stolen Stormtrooper Blaster Rifle */
public class Card_215_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_19"); // Stolen Stormtrooper Blaster Rifle
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                    put("boshek", "1_4"); // BoShek
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StolenStormtrooperBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Stolen Stormtrooper Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void StolenStormtrooperBlasterRifleDeploysOnYourRebelButNotOnAlien() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("boshek"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("boshek")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    private VirtualTableScenario GetFired(String user, String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(user), scn.GetDSCard("trooper"), scn.GetDSCard("speeder"));
        scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard(user), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void StolenStormtrooperBlasterRifleHitsCharacterIfDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = GetFired("luke", "trooper", 1);
        assertTrue(scn.GetDSCard("trooper").isHit());
        scn = GetFired("luke", "trooper", 0);
        assertFalse(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void StolenStormtrooperBlasterRifleAddsAnotherOneWhenTargetingVehicle() {
        var scn = GetFired("luke", "speeder", 5);
        assertTrue(scn.GetDSCard("speeder").isHit());
        scn = GetFired("luke", "speeder", 4);
        assertFalse(scn.GetDSCard("speeder").isHit());
    }

    @Test
    public void StolenStormtrooperBlasterRifleTargetHitByChewieMayNotSatisfyAttrition() {
        var scn = GetFired("chewie", "trooper", 5);
        assertTrue(scn.GetDSCard("trooper").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("trooper")));
        scn = GetFired("luke", "trooper", 5);
        assertTrue(scn.GetDSCard("trooper").isHit());
        assertFalse(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetDSCard("trooper")));
    }
}
