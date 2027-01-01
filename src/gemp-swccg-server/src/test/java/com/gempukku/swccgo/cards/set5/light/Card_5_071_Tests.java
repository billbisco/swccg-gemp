package com.gempukku.swccgo.cards.set5.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Surreptitious Glance */
public class Card_5_071_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_71"); // Surreptitious Glance
                    put("lobot", "5_6"); // Lobot
                    put("lando", "5_5"); // Lando Calrissian
                    put("sector", "5_77"); // Bespin: Cloud City
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("deal", "5_115"); // Dark Deal
                    put("dslando", "5_99"); // Lando Calrissian
                    put("lower", "5_171"); // Cloud City: Lower Corridor
                    put("chasm", "5_167"); // Cloud City: Chasm Walkway
                    put("tower", "5_170"); // Cloud City: Incinerator
                    put("trooper", "1_194"); // Stormtrooper
                    put("bespin", "5_164"); // Bespin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SurreptitiousGlanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Surreptitious Glance", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader draws a battle destiny of 5 against Lobot and the given Lando at Chasm Walkway. */
    private VirtualTableScenario GetBattleDestiny(boolean yourLando) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lobot"), scn.GetDSCard("vader"));
        if (yourLando) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Cancel battle destiny");
    }
    @Test
    public void SurreptitiousGlanceCancelsOpponentsBattleDestinyWhenLobotAndYourLandoInBattle() {
        var scn = GetBattleDestiny(true);
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void SurreptitiousGlanceMayNotCancelBattleDestinyWithoutYourLando() {
        var scn = GetBattleDestiny(false);
        assertFalse(IsOffered(scn));
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }
    @Test
    public void SurreptitiousGlanceCancelsDarkDealForFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("sector"));
        scn.AttachCardsTo(scn.GetLSCard("sector"), scn.GetDSCard("deal"));
        scn.MoveCardsToLocation(scn.GetLSCard("sector"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(4);
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel Dark Deal");
        scn.PassAllResponses();
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("deal"))) scn.LSChooseCard(scn.GetDSCard("deal"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("deal"));
        assertEquals(0, scn.GetLSForcePileCount());
    }
}
