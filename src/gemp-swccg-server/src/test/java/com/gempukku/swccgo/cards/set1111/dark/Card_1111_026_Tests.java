package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1111_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "12_13");
                    put("trooper", "1_28");
                    put("jediSaber", "1_155");
                    put("lsBlaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1111_26");
                    put("otherVader", "1_168");
                    put("saber", "1_314");
                    put("blaster", "1_317");
                    put("tarkin", "1_179");
                    put("black2", "1_299");
                    put("tatooine", "1_289");
                    put("epicDuel", "5_129");
                    put("circle", "1_271");
                }},
                10, 10,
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
    public void LordVaderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();
        assertEquals("Lord Vader", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VADER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LordVaderAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var black2 = scn.GetDSCard("black2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), black2);
        scn.BoardAsPilot(black2, scn.GetDSCard("vader"));
        assertEquals(4, scn.GetPower(black2));
    }

    @Test
    public void LordVaderDefenseValueIsTwoHigherWhileArmedWithAnyWeapon() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(6, scn.GetDefense(vader));
        scn.AttachCardsTo(vader, scn.GetDSCard("blaster"));
        assertEquals(8, scn.GetDefense(vader));
    }

    @Test
    public void LordVaderIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }

    /** Vader and Tarkin with an Imperial Blaster on Vader, facing Mace Windu; Dark Side's deploy phase. */
    private VirtualTableScenario AtSameSite(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetLSCard("mace"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    private void Lose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var action = new TopLevelGameTextAction(scn.GetDSStartingLocation(), scn.DS, scn.GetDSStartingLocation().getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, card));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
    }

    private void PassUntilDeployOffered(VirtualTableScenario scn) {
        var vader = scn.GetDSCard("vader");
        while (!(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(vader, "Deploy"))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void LordVaderMayDeployYourLightsaberJustLostFromSameSiteForFreeAndThenUseTwoWeapons() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        AtSameSite(scn);
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), saber);
        assertEquals(1, scn.GetIconCount(vader, Icon.WARRIOR));
        int force = scn.GetDSForcePileCount();

        Lose(scn, saber);
        PassUntilDeployOffered(scn);
        scn.DSUseCardAction(vader, "Deploy");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(2, scn.GetIconCount(vader, Icon.WARRIOR));

        scn.LSPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("mace"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(saber, "Fire"));
    }

    @Test
    public void LordVaderUsesOnlyOneWeaponWithALightsaberDeployedNormally() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        AtSameSite(scn);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(1, scn.GetIconCount(vader, Icon.WARRIOR));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("mace"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(saber, "Fire"));
    }

    @Test
    public void LordVaderMayDeployYourLightsaberLostWithItsCharacter() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        AtSameSite(scn);
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), saber);

        Lose(scn, scn.GetDSCard("tarkin"));
        scn.PassAllResponsesUntil("Choose card to put on Lost Pile");
        scn.DSChooseCard(saber);
        PassUntilDeployOffered(scn);
        scn.DSUseCardAction(vader, "Deploy");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertEquals(2, scn.GetIconCount(vader, Icon.WARRIOR));
    }

    @Test
    public void LordVaderDoesNotDeployAnOpponentsLightsaber() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("jediSaber");
        AtSameSite(scn);
        scn.AttachCardsTo(scn.GetLSCard("mace"), saber);
        CheckNotOffered(scn, saber);
    }

    @Test
    public void LordVaderMayLeaveTheLostLightsaberInLostPile() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        AtSameSite(scn);
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), saber);
        Lose(scn, saber);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, saber);
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("vader"), Icon.WARRIOR));
    }

    @Test
    public void LordVaderDoesNotDeployALightsaberLostFromAnotherSite() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        AtSameSite(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), saber);
        CheckNotOffered(scn, saber);
    }

    @Test
    public void LordVaderDoesNotDeployALostWeaponThatIsNotALightsaber() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("lsBlaster");
        AtSameSite(scn);
        scn.AttachCardsTo(scn.GetLSCard("mace"), blaster);
        CheckNotOffered(scn, blaster);
    }

    private void CheckNotOffered(VirtualTableScenario scn, PhysicalCardImpl weapon) {
        Lose(scn, weapon);
        int windows = 0;
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            if (scn.GetDecidingPlayer().equals(scn.DS)) {
                windows++;
                assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("vader"), "Deploy"));
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(windows > 0);
        assertInZone(Zone.LOST_PILE, weapon);
    }

    private VirtualTableScenario DuelReady(String vader, boolean epicDuel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vader), scn.GetLSCard("mace"));
        if (epicDuel) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        return scn;
    }

    @Test
    public void LordVaderMayEpicDuelAnyJediWithTheCircleIsNowComplete() {
        var scn = DuelReady("vader", true);
        var circle = scn.GetDSCard("circle");
        assertFalse(scn.DSCardPlayAvailable(circle, "Initiate duel"));
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(6);
        scn.DSPlayCard(circle, "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("mace"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        // Mace 7 + 5 + 6 beats Vader 6 + 1 + 2; "If Vader loses, place him out of play"
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("mace"));
    }

    @Test
    public void LordVaderNeedsEpicDuelToDuelAnyJedi() {
        var scn = DuelReady("vader", false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("circle")));
    }

    @Test
    public void LordVaderLetsOnlyHimselfEpicDuelAnyJedi() {
        var scn = DuelReady("otherVader", true);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("circle")));
    }
}
