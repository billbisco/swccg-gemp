package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_2_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sorry", "2_57");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("trooper", "1_194");
                    put("seeker", "1_323");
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
    public void SorryAboutTheMessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sorry").getBlueprint();

        assertEquals("Sorry About The Mess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card);
    }

    private void playAt(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl target, int destiny) {
        var sorry = scn.GetLSCard("sorry");
        var rifle = scn.GetLSCard("rifle");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, shooter, target);
        scn.AttachCardsTo(shooter, rifle);
        scn.MoveCardsToLSHand(sorry);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(sorry);
        scn.LSChooseCard(rifle);
        scn.PassResponses("Playing");
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
    }

    @Test
    public void SorryAboutTheMessFiresWeaponDuringYourControlPhaseAndHitTargetIsLost() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var sorry = scn.GetLSCard("sorry");
        var trooper = scn.GetDSCard("trooper");

        playAt(scn, luke, trooper, 7);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper, sorry);
    }

    @Test
    public void SorryAboutTheMessMayAddOneToWeaponDestinyOnlyIfHanFires() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var bossk = scn.GetDSCard("bossk");

        //Blaster Rifle (+1) against Bossk's ability of 2: Han's 1 makes the difference
        playAt(scn, han, bossk, 1);
        scn.LSUseCardAction(scn.GetLSCard("sorry"), "Add 1");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, bossk);

        var scn2 = GetScenario();
        playAt(scn2, scn2.GetLSCard("luke"), scn2.GetDSCard("bossk"), 1);
        assertFalse(LSOffered(scn2, scn2.GetLSCard("sorry")));
        scn2.PassAllResponses();
        assertAtLocation(scn2.GetLSStartingLocation(), scn2.GetDSCard("bossk"));
    }

    @Test
    public void SorryAboutTheMessMayNotBePlayedOutsideYourControlPhase() {
        var scn = GetScenario();
        var sorry = scn.GetLSCard("sorry");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, trooper);
        scn.AttachCardsTo(luke, rifle);
        scn.MoveCardsToLSHand(sorry);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(sorry));
    }
}
