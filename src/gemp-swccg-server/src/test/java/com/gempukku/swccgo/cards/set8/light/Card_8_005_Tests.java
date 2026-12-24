package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_8_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("delevar", "8_5");
                    put("medLab", "3_60");
                    put("fx", "3_9");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("nikto", "6_115");
                    put("blaster", "6_178");
                    put("warRoom", "3_145");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void CorporalDelevarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("delevar").getBlueprint();

        assertEquals("Corporal Delevar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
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
    }

    @Test
    public void CorporalDelevarPreventsForfeitOfYourCharacterAtSameLocationFromBeingReduced() {
        var scn = GetScenario();
        var delevar = scn.GetLSCard("delevar");
        var rebel = scn.GetLSCard("rebel");
        var nikto = scn.GetDSCard("nikto");
        var blaster = scn.GetDSCard("blaster");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, delevar, rebel, nikto);
        scn.AttachCardsTo(nikto, blaster);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        int forfeit = scn.GetForfeit(rebel);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(forfeit, scn.GetForfeit(rebel));
    }

    @Test
    public void CorporalDelevarDoesNotProtectForfeitAtAnotherLocation() {
        var scn = GetScenario();
        var delevar = scn.GetLSCard("delevar");
        var rebel = scn.GetLSCard("rebel");
        var nikto = scn.GetDSCard("nikto");
        var blaster = scn.GetDSCard("blaster");
        var warRoom = scn.GetDSCard("warRoom");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(lsSite, delevar);
        scn.MoveCardsToLocation(warRoom, rebel, nikto);
        scn.AttachCardsTo(nikto, blaster);
        scn.DSStartBattleAndSkipToWeaponsSegment(warRoom);
        int forfeit = scn.GetForfeit(rebel);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(forfeit - 2, scn.GetForfeit(rebel));
    }

    @Test
    public void CorporalDelevarAtEchoMedLabProtectsForfeitAtOtherHothSites() {
        var scn = GetScenario();
        var delevar = scn.GetLSCard("delevar");
        var medLab = scn.GetLSCard("medLab");
        var rebel = scn.GetLSCard("rebel");
        var nikto = scn.GetDSCard("nikto");
        var blaster = scn.GetDSCard("blaster");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(medLab);
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(medLab, delevar);
        scn.MoveCardsToLocation(warRoom, rebel, nikto);
        scn.AttachCardsTo(nikto, blaster);
        scn.DSStartBattleAndSkipToWeaponsSegment(warRoom);
        int forfeit = scn.GetForfeit(rebel);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(forfeit, scn.GetForfeit(rebel));
    }

    @Test
    public void CorporalDelevarAllowsYourCharacterJustForfeitedToBePlacedInUsedPileWithFXDroid() {
        var scn = GetScenario();
        var delevar = scn.GetLSCard("delevar");
        var fx = scn.GetLSCard("fx");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, delevar, fx, rebel, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(rebel);
        scn.DSPass();
        scn.LSUseCardAction(delevar, "Used Pile");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(rebel));
        assertFalse(scn.GetLSLostPile().contains(rebel));
    }
}
