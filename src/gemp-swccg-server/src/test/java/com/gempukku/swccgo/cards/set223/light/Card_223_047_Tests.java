package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_223_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("access", "223_47");
                    put("grabber", "12_37");
                    put("droid", "2_14");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("crew", "1_266");
                    put("warRoom", "1_287");
                    put("imperial", "1_194");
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
    public void ScompLinkAccessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("access").getBlueprint();

        assertEquals("Scomp Link Access", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_23);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ScompLinkAccessStacksOpponentsInterruptOnYourGrabber() {
        var scn = GetScenario();
        var access = scn.GetLSCard("access");
        var grabber = scn.GetLSCard("grabber");
        var crew = scn.GetDSCard("crew");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(grabber);
        scn.MoveCardsToLSHand(access);
        scn.MoveCardsToDSHand(crew);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(crew);
        scn.PassForceUseResponses();
        scn.LSPlayCard(access);
        scn.LSChooseCard(grabber);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(grabber, crew));
        assertInZone(Zone.TOP_OF_USED_PILE, access);
    }

    @Test
    public void ScompLinkAccessLosesYourDroidAtAScompLinkToCancelABattleAtAnInteriorSite() {
        var scn = GetScenario();
        var access = scn.GetLSCard("access");
        var droid = scn.GetLSCard("droid");
        var trooper = scn.GetLSCard("trooper");
        var warRoom = scn.GetDSCard("warRoom");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, droid, trooper, imperial);
        scn.MoveCardsToLSHand(access);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(warRoom);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(access);
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, droid);
        assertFalse(scn.IsActiveBattle());
    }
}
