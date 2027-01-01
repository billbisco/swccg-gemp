package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Qui-Gon's Lightsaber */
public class Card_13_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_40"); // Qui-Gon's Lightsaber
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("knight", "13_33"); // Obi-Wan Kenobi, Jedi Knight
                    put("rebelObiwan", "1_21"); // Obi-Wan Kenobi
                    put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("atst", "8_173"); // Tempest Scout 2
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void QuiGonsLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Qui-Gon's Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON_JINNS_LIGHTSABER);
        }});
    }

    @Test
    public void QuiGonsLightsaberDeploysForFreeOnQuiGonOrEpisodeIObiWan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("padawan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("quigon")));
        scn.LSChooseCard(scn.GetLSCard("padawan"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("padawan"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonsLightsaberDoesNotDeployOnObiWanWithoutTheEpisodeIIcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebelObiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    /** Qui-Gon swings at this character with these two destiny draws. */
    private VirtualTableScenario Swing(String target, int destiny1, int destiny2) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("atst"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny2);
        scn.PrepareLSDestiny(destiny1);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("atst")));
        scn.LSChooseCard(scn.GetDSCard(target));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void QuiGonsLightsaberHitsAndMakesForfeitZeroWhenTotalDestinyIsGreaterThanDefenseValue() {
        var scn = Swing("tarkin", 1, 3); // 4 > 3
        assertTrue(scn.GetDSCard("tarkin").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("tarkin")));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void QuiGonsLightsaberMissesWhenTotalDestinyEqualsDefenseValue() {
        var scn = Swing("vader", 2, 4); // 6 = 6
        assertFalse(scn.GetDSCard("vader").isHit());
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void QuiGonsLightsaberOpponentLosesOneForceWhenADarkJediIsHit() {
        var scn = Swing("vader", 3, 4); // 7 > 6
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        assertTrue(scn.AwaitingDSForceLossPayment());
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    /** Vader initiates lightsaber combat with Obi-Wan at Theed Palace Hallway; both have ability 6 and draw 2 and 4. */
    private VirtualTableScenario GetLightsaberCombatScenario(boolean withLightsaber) {
        var scn = GetScenario();
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(VirtualTableScenario.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, VirtualTableScenario.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard("knight"), scn.GetDSCard("vader"));
        if (withLightsaber)
            scn.AttachCardsTo(scn.GetLSCard("knight"), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(2), scn.GetDSDestiny(4));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(2), scn.GetLSDestiny(4));
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("knight"));
        for (int i = 0; i < 75 && scn.GetCurrentDecision().getText().contains("Optional responses"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void QuiGonsLightsaberAddsOneToLightsaberCombatTotal() {
        var tied = GetLightsaberCombatScenario(false);
        assertFalse(tied.AwaitingDSForceLossPayment());
        assertFalse(tied.AwaitingLSForceLossPayment());
        assertTrue(GetLightsaberCombatScenario(true).AwaitingDSForceLossPayment());
    }
}
