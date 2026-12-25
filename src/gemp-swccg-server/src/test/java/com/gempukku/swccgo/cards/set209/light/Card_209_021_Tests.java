package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertTrue;

/** Odin Nesloor & •First Aid */
public class Card_209_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_21"); // Odin Nesloor & First Aid
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("blaster", "1_152"); // Blaster
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                    put("cantina", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("disarmed", "1_214"); // Disarmed
                    put("trooper", "1_194"); // Stormtrooper
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001
                    put("driver", "15_164"); // Gweeta
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OdinNesloorAndFirstAidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Odin Nesloor & First Aid", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OdinNesloorAndFirstAidProtectsCharacterAboutToBeHitForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        int force = scn.GetLSForcePileCount();
        for (int i = 0; i < 30 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertTrue(scn.game().getModifiersQuerying().cannotSatisfyAttrition(scn.gameState(), scn.GetLSCard("luke")));
    }

    @Test
    public void OdinNesloorAndFirstAidCancelsDisarmed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("disarmed"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster")));
    }

    @Test
    public void OdinNesloorAndFirstAidCancelsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("mos"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("mos"), scn.GetDSCard("speeder"));
        scn.BoardAsPilot(scn.GetDSCard("speeder"), scn.GetDSCard("driver"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("speeder"), "react");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("mos"), scn.GetDSCard("speeder"));
    }

    private VirtualTableScenario GetTransport() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    @Test
    public void OdinNesloorAndFirstAidTransportsCharactersToExteriorOrBattlegroundSite() {
        var scn = GetTransport();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("mos"), scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("mos"));
        scn.PrepareLSDestiny(2);
        int force = scn.GetLSForcePileCount();
        scn.LSChooseCards(scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("mos"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void OdinNesloorAndFirstAidIsLostWhenYouDeclineToPayForTransport() {
        var scn = GetTransport();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        scn.LSChooseCard(scn.GetLSCard("mos"));
        scn.PrepareLSDestiny(2);
        scn.LSChooseCards(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
