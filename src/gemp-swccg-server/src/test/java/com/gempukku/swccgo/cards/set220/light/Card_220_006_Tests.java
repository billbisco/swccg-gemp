package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

public class Card_220_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beskar", "220_6");
                    put("mando", "216_30");
                    put("luke", "1_19");
                    put("beskar2", "220_6");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("blaster", "1_317");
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
    public void BeskarDeflectionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("beskar").getBlueprint();

        assertEquals("Beskar Deflection", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_20);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario HitByBlaster(String target) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("beskar"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("mando"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Fire");
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        scn.PassResponses("Just drew");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        scn.PassResponses("ABOUT_TO_BE_HIT");
        return scn;
    }

    @Test
    public void BeskarDeflectionOpponentRestoresMandalorianOrHasShooterHit() {
        //test1: opponent restores Mandalorian; test2: opponent has the shooter hit; test3: Used Interrupt
        var scn = HitByBlaster("mando");
        var beskar = scn.GetLSCard("beskar");
        var mando = scn.GetLSCard("mando");
        assertTrue(mando.isHit());
        scn.LSPlayCard(beskar, "Have opponent choose");
        scn.PassAllResponses();
        scn.DSChoose("Restore Heavy Infantry Mandalorian to normal");
        scn.PassAllResponses();
        assertFalse(mando.isHit()); //test1
        assertFalse(scn.GetDSCard("trooper").isHit()); //test1
        assertInZone(Zone.USED_PILE, beskar); //test3
        scn = HitByBlaster("mando");
        scn.LSPlayCard(scn.GetLSCard("beskar"), "Have opponent choose");
        scn.PassAllResponses();
        scn.DSChoose("Make Stormtrooper hit");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("mando").isHit()); //test2
        assertTrue(scn.GetDSCard("trooper").isHit()); //test2
    }

    @Test
    public void BeskarDeflectionMayNotBePlayedForCharacterWhoIsNotMandalorian() {
        var scn = HitByBlaster("luke");
        var beskar = scn.GetLSCard("beskar");
        var luke = scn.GetLSCard("luke");
        assertTrue(luke.isHit());
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(beskar, "Have opponent choose"));
    }

    private VirtualTableScenario BattleDestinyJustDrawn(boolean mandalorianHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("beskar"), scn.GetLSCard("beskar2"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(mandalorianHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("mando"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        return scn;
    }

    @Test
    public void BeskarDeflectionAddsTwoToJustDrawnDestinyWithMandalorianInBattleOncePerGame() {
        //test1: adds 2; test2: Lost Interrupt; test3: no Mandalorian in battle
        var scn = BattleDestinyJustDrawn(true);
        var beskar = scn.GetLSCard("beskar");
        var beskar2 = scn.GetLSCard("beskar2");
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(beskar, "Add 2");
        scn.PassResponses("Playing");
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(beskar2, "Add 2"));
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(3 + 2, scn.GetLSTotalDestiny()); //test1
        assertInZone(Zone.LOST_PILE, beskar); //test2
        scn = BattleDestinyJustDrawn(false);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("beskar"), "Add 2")); //test3
    }
}
