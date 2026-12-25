package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_7_314_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("ls_eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("swoop", "7_314");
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
    public void FlareSRacingSwoopStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("swoop").getBlueprint();

        assertEquals("Flare-S Racing Swoop", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        assertEquals(5, card.getManeuver(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWOOP);
        }});
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    private float Landspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), card);
    }

    @Test
    public void FlareSRacingSwoopHasLandspeedOfDriversAbility() {
        var scn = GetScenario();
        var swoop = scn.GetDSCard("swoop");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), swoop);
        scn.BoardAsPilot(swoop, bossk);
        assertEquals(2, Landspeed(scn, swoop), scn.epsilon);
        assertEquals(1, scn.GetPassengerCapacity(swoop));
    }

    @Test
    public void FlareSRacingSwoopMayFollowOpponentsCharacterThatJustMovedFromSameSite() {
        var scn = GetScenario();
        var swoop = scn.GetDSCard("swoop");
        var bossk = scn.GetDSCard("bossk");
        var luke = scn.GetLSCard("luke");
        var ls_eisley = scn.GetLSCard("ls_eisley");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(ls_eisley);
        scn.MoveCardsToLocation(site, swoop, luke);
        scn.BoardAsPilot(swoop, bossk);
        scn.DSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(luke, ls_eisley);
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING");
        for (int i = 0; i < 4 && !DSOffered(scn, swoop); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(swoop, "Follow");
        scn.PassAllResponses();
        assertAtLocation(ls_eisley, luke, swoop);
    }
}
