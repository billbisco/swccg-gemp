package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("farm", "1_132");
                    put("alter", "1_69");
                }},
                new HashMap<>() {{
                    put("aratech", "8_117");
                    put("carida", "8_156");
                    put("bike", "8_169");
                    put("bike2", "8_169");
                    put("scout", "8_92");
                    put("scout2", "8_92");
                    put("ship", "1_301");
                }},
                10,
                10,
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
    public void AratechCorporationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aratech").getBlueprint();

        assertEquals("Aratech Corporation", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }


    /** Aratech Corporation is on Carida; two speeder bikes stand at Marketplace, the first with a biker scout aboard. */
    private void SetupSpeederBikes(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        var carida = scn.GetDSCard("carida");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(carida);
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.AttachCardsTo(carida, scn.GetDSCard("aratech"));
        scn.MoveCardsToLocation(marketplace, bike, scn.GetDSCard("bike2"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(bike, scn.GetDSCard("scout"));
    }

    @Test
    public void AratechCorporationDeploysOnlyOnCarida() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        var carida = scn.GetDSCard("carida");
        scn.StartGame();
        scn.MoveCardsToDSHand(aratech);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveLocationToTable(carida);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(aratech);
        assertTrue(scn.DSHasCardChoiceAvailable(carida));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(carida);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(carida, aratech));
    }

    @Test
    public void AratechCorporationAddsOneToPowerAndForfeitOfBikesPilotedByBikerScouts() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        SetupSpeederBikes(scn);
        // printed forfeit 3; Biker Scout Trooper adds 3 to power 1
        assertEquals(4, scn.GetForfeit(bike));
        assertEquals(5, scn.GetPower(bike));
        assertEquals(3, scn.GetForfeit(bike2));
    }

    @Test
    public void AratechCorporationLetsPilotedSpeederBikeFollowOpponentsCharacterForFree() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.SkipToLSTurn(Phase.MOVE);
        int forcePile = scn.GetDSForcePileCount();
        scn.LSMoveCard(luke, farm);
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        assertTrue(scn.DSHasCardChoiceAvailable(bike));
        assertTrue(scn.DSHasCardChoiceNotAvailable(bike2));
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertAtLocation(farm, luke, bike);
        assertTrue(scn.IsAboardAsPilot(bike, scn.GetDSCard("scout")));
        assertAtLocation(scn.GetDSStartingLocation(), bike2);
        assertEquals(forcePile, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void AratechCorporationLetsTwoSpeederBikesFollowTheSameCharacter() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var bike2 = scn.GetDSCard("bike2");
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.BoardAsPilot(bike2, scn.GetDSCard("scout2"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(luke, farm);
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(bike);
        for (int i = 0; i < 12 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("follow")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Have speeder bike follow");
        scn.DSChooseCard(bike2);
        scn.PassAllResponses();
        assertAtLocation(farm, luke, bike, bike2);
    }

    @Test
    public void AratechCorporationDoesNotFollowYourOwnCard() {
        var scn = GetScenario();
        var scout2 = scn.GetDSCard("scout2");
        var farm = scn.GetLSCard("farm");
        SetupSpeederBikes(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout2);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scout2, farm);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
    }
}
