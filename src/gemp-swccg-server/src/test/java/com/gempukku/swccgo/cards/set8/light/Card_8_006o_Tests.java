package com.gempukku.swccgo.cards.set8.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_006o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("janse", "8_6o");
                    put("rifle", "8_84");
                    put("mess", "2_57");
                    put("blaster", "1_152");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("tarkin", "1_179");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void CorporalJansePrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("janse").getBlueprint();

        assertEquals("Corporal Janse", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private boolean hitsTarkinWithBlaster(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        var site = scn.GetDSStartingLocation();
        var tarkin = scn.GetDSCard("tarkin");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(site, shooter, tarkin);
        scn.AttachCardsTo(shooter, blaster);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(tarkin);
        scn.PassAllResponses();
        return tarkin.isHit();
    }


    @Test
    public void CorporalJansePrintedAddsOneToHisCharacterWeaponDestinyDraws() {
        var scn = GetScenario();
        var janse = scn.GetLSCard("janse");
        assertTrue(hitsTarkinWithBlaster(scn, janse, 3)); //defense value 3
    }

    @Test
    public void CorporalJansePrintedAddsNoMoreThanOne() {
        var scn = GetScenario();
        var janse = scn.GetLSCard("janse");
        assertFalse(hitsTarkinWithBlaster(scn, janse, 2));
    }

    @Test
    public void CorporalJansePrintedDoesNotHelpAnotherShooter() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        assertFalse(hitsTarkinWithBlaster(scn, han, 3));
    }

    @Test
    public void CorporalJansePrintedMakesSorryAboutTheMessAUsedInterruptWhenHeSnipesAnAdjacentSite() {
        var scn = GetScenario();
        var janse = scn.GetLSCard("janse");
        var rifle = scn.GetLSCard("rifle");
        var mess = scn.GetLSCard("mess");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, janse);
        scn.MoveCardsToLocation(ancient, tarkin);
        scn.AttachCardsTo(janse, rifle);
        scn.MoveCardsToLSHand(mess);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(mess, "Fire a weapon");
        scn.LSChooseCard(rifle);
        scn.PrepareLSDestiny(0);
        scn.PassAllResponses(); //Tarkin is the only target
        assertFalse(tarkin.isHit());
        assertInZone(Zone.USED_PILE, mess);
    }

    @Test
    public void CorporalJansePrintedLeavesSorryAboutTheMessALostInterruptWhenHeFiresAtHisOwnSite() {
        var scn = GetScenario();
        var janse = scn.GetLSCard("janse");
        var rifle = scn.GetLSCard("rifle");
        var mess = scn.GetLSCard("mess");
        var dark = scn.GetDSCard("dark");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, janse, tarkin);
        scn.AttachCardsTo(janse, rifle);
        scn.MoveCardsToLSHand(mess);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(mess, "Fire a weapon");
        scn.LSChooseCard(rifle);
        scn.PrepareLSDestiny(0);
        scn.PassAllResponses(); //Tarkin is the only target
        assertFalse(tarkin.isHit());
        assertInZone(Zone.LOST_PILE, mess);
    }
}
