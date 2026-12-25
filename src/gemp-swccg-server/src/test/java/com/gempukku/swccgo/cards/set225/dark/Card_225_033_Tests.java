package com.gempukku.swccgo.cards.set225.dark;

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

/** The Grand Inquisitor's Lightsaber */
public class Card_225_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("dodge", "5_45"); // Dodge
                }},
                new HashMap<>() {{
                    put("card", "225_33"); // The Grand Inquisitor's Lightsaber
                    put("brother", "213_5"); // Eighth Brother
                    put("grand", "210_46"); // The Grand Inquisitor
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheGrandInquisitorsLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Grand Inquisitor's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_25);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void TheGrandInquisitorsLightsaberDeploysOnlyOnInquisitor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brother"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("brother"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("brother"), scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetFired(String user, int destiny1, int destiny2) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(user), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard(user), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TheGrandInquisitorsLightsaberHitTargetMayNotSatisfyAttrition() {
        var scn = GetFired("brother", 3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard("luke")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        scn = GetFired("brother", 3, 1);
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void TheGrandInquisitorsLightsaberTargetHitByGrandInquisitorIsForfeitZero() {
        var scn = GetFired("grand", 3, 2);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    private boolean MayPlayDodge(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("brother"));
        scn.AttachCardsTo(scn.GetDSCard("brother"), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dodge"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        while (!scn.AwaitingLSWeaponsSegmentActions() && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("dodge"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.LSCardPlayAvailable(scn.GetLSCard("dodge"));
    }

    @Test
    public void TheGrandInquisitorsLightsaberDodgeMayNotTargetCharactersHere() {
        assertTrue(MayPlayDodge(false));
        assertFalse(MayPlayDodge(true));
    }
}
