package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual slips that decks name and that play differently from the 2006 card, each beside the current card. */
public class OriginalVirtualSlipTextsTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    private static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    private static PhysicalCardImpl card(VirtualTableScenario scn, boolean dark, String name) {
        return dark ? scn.GetDSCard(name) : scn.GetLSCard(name);
    }

    @Test
    public void EachVersionHasItsTextAndDates() {
        String trooper = "Destiny +2 when drawn for weapon or battle destiny. While armed with a Blaster Rifle, forfeit +2 and draws one battle destiny if not able to otherwise.";
        String[][] rows = {
                {"1102_19o", "Printed", "2003-02-04", "2006-12-04", trooper},
                {"1102_45o", "Printed", "2003-02-04", "2006-12-04", trooper},
                {"1104_28o", "Printed", "2003-02-04", "2006-12-04", "May add 2 pilots and 8 passengers. Immune to attrition < 4. While in battle, just after drawing battle destiny, may lose X cards from hand to add X to attrition against opponent."},
                {"1104_11o2", "PC-E1", "2003-06-10", "2006-12-04", "Deploy Hoth, Echo Command Center, and Main Power Generators. May deploy Echo Base Garrison and/or Maneuvering Flaps. For remainder of game, you may not play Hoth Sentry or non-Hoth locations (except Rendezvous Point), and you may only play T-47 Battle Formation twice. While this side up, once per turn, you may [download] one exterior Hoth site or non-unique Rebel to Hoth. Flip this card during your move phase if your T-47s and/or non-unique Rebels control 3 exterior Hoth sites. Place out of play if 1st Marker \"blown away.\""},
                {"1105_18o2", "PC-E1", "2003-06-19", "2006-12-04", "Deploy on table. Opponent may not look at or remove cards from your hand while you hold < 13 cards (except with Monnok). Once per turn, you may peek at any face down card just placed on table, [upload] Logistical Delay, or lose 2 Force to cancel a Political Effect. [Immune to Alter]"},
                {"1106_48o", "Printed", "2004-01-12", "2006-12-04", "Deploy on table. If Boba Fett with destiny < 3 and Vader are in a battle together, neither may be excluded or lost until the battle is over. Slave I is destiny +2 when drawn for weapon or battle destiny. Lose this card to add 3 to Fett's weapon destiny total."},
                {"1107_7o", "Printed", "2004-07-16", "2006-12-04", "Deploys for free on a Rebel or alien without armor. Character gains spy skill, armor = 4, and adds 2 to immunity to attrition. Once per turn, you may [upload] Undercover. While opponent has a Black Sun agent, thief, spy, smuggler, or gangster on table, you may add 1 to your destiny draws."},
                {"1107_12o2", "PC-E1", "2004-10-12", "2006-12-04", "Once per game, you may add X to a Force drain, where X = the value of X on Firepower (V). While at a battleground, your Force drains and Force drain bonuses at same and related planet sites may not be canceled. Blaster Rifle is a \"matching weapon\" for Bane. Immune to attrition < 3."},
                {"1230_92o", "Printed", "2008-08-15", "2009-10-02", "Deploy on table. Once per turn, during a battle at a Jabba's Palace site, your destiny draws are each +1 and your Interrupts may not be canceled. May place this Effect out of play to cause a player to activate 2 Force."},
        };
        for (String[] row : rows) {
            var card = info(row[0], row[1], LocalDate.parse(row[2]), row[4]);
            assertEquals(row[0], LocalDate.parse(row[3]), card.getTextState().supersededOn());
        }
    }

    // ---- Stormtrooper (V), Rebel Trooper (V)

    @Test
    public void TroopersFirstSlipNeedsOnlyTheRifleTheCurrentCardAlsoToBePresentAtASite() {
        for (String id : new String[]{"1102_45o", "1102_45", "1102_19o", "1102_19"}) {
            boolean dark = id.startsWith("1102_45"), first = id.endsWith("o");
            var scn = dark ? scenario("D:trooper=" + id, "D:rifle=1_312", "D:vehicle=8_171")
                    : scenario("L:trooper=" + id, "L:rifle=1_153", "L:vehicle=1_150");
            var site = scn.GetDSStartingLocation();
            var trooper = card(scn, dark, "trooper");
            var vehicle = card(scn, dark, "vehicle");
            scn.StartGame();
            scn.MoveCardsToLocation(site, trooper, vehicle);
            assertEquals(id + " unarmed", 2, query(scn).getForfeit(scn.gameState(), trooper), 0);
            scn.AttachCardsTo(trooper, card(scn, dark, "rifle"));
            assertEquals(id + " present", 4, query(scn).getForfeit(scn.gameState(), trooper), 0);
            if (dark) scn.BoardAsPilot(vehicle, trooper);
            else scn.BoardAsPassenger(vehicle, trooper);
            assertEquals(id + " aboard", first ? 4 : 2, query(scn).getForfeit(scn.gameState(), trooper), 0);
        }
    }

    // ---- Blizzard 1 (V)

    @Test
    public void BlizzardFirstSlipAddsAttritionOnlyAfterDrawingBattleDestiny() {
        for (String id : new String[]{"1104_28o", "1104_28"}) {
            for (boolean drawing : new boolean[]{true, false}) {
                boolean first = id.endsWith("o");
                String name = id + (drawing ? " drawing" : " not drawing");
                var scn = scenario("L:luke=1_19", "D:blizzard=" + id, "D:pilot=" + (drawing ? "1_168" : "1_180"));
                var site = scn.GetDSStartingLocation();
                var blizzard = scn.GetDSCard("blizzard");
                scn.StartGame();
                scn.MoveCardsToLocation(site, blizzard, scn.GetLSCard("luke"));
                scn.BoardAsPilot(blizzard, scn.GetDSCard("pilot"));
                scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2));
                scn.DSStartBattleAndSkipToWeaponsSegment(site);
                boolean[] offered = new boolean[1];
                int[] drawn = new int[1];
                stepUntil(scn, () -> {
                    if (offered(scn, DS, blizzard, "Lose cards from hand")) {
                        offered[0] = true;
                        drawn[0] = scn.gameState().getBattleState().getNumBattleDestinyDrawn(DS);
                    }
                    return offered[0] || scn.gameState().getBattleState() == null || scn.gameState().getBattleState().isReachedDamageSegment();
                });
                assertEquals(name, !first || drawing, offered[0]);
                if (!offered[0]) continue;
                assertEquals(name, first ? 1 : 0, drawn[0]);
                scn.DSUseCardAction(blizzard, "Lose cards from hand");
                scn.DSDecided(1);
                scn.DSChooseCard(scn.GetDSFiller(1));
                stepUntil(scn, () -> zone(scn.GetDSFiller(1)) == Zone.LOST_PILE);
            }
        }
    }

    // ---- Liberation (V)

    @Test
    public void LiberationErratumCountsMarkerSitesWithASpeederAndARebelButNotTheFirstMarker() {
        for (String id : new String[]{"1104_11o", "1104_11o2"}) {
            var scn = scenario("L:m1=3_61", "L:m2=3_63", "L:m3=3_62", "L:t1=3_69", "L:t2=3_69", "L:t3=3_69", "L:rebel1=1_28", "L:rebel2=1_28", "L:alien=1_4");
            scn.StartGame();
            for (int i = 1; i <= 3; ++i) {
                scn.MoveLocationToTable(scn.GetLSCard("m" + i));
                scn.MoveCardsToLocation(scn.GetLSCard("m" + i), scn.GetLSCard("t" + i));
                scn.BoardAsPilot(scn.GetLSCard("t" + i), i == 3 ? scn.GetLSCard("alien") : scn.GetLSCard("rebel" + i));
            }
            var liberation = OlderVmTexts.onTable(scn, LS, id);
            scn.gameState().flipCard(scn.game(), liberation, true);
            toPhase(scn, LS, Phase.CONTROL, 3);
            assertTrue(liberation.isFlipped());
            var first = Filters.and(Filters.First_Marker, Filters.controls(LS));
            assertTrue(Filters.canSpot(scn.game(), null, first));
            assertTrue(id, offered(scn, LS, liberation, "Make opponent lose " + (id.equals("1104_11o") ? 3 : 1) + " Force"));
        }
    }

    // ---- Scrambled Transmission (V)

    @Test
    public void ScrambledTransmissionRevisedSlipLetsMonnokThrough() {
        for (String id : new String[]{"1105_18o", "1105_18o2"}) {
            var scn = scenario("L:scrambled=" + id, "D:monnok=2_135", "D:other=1_237");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("scrambled"));
            assertEquals(id, id.equals("1105_18o"), query(scn).mayNotLookAtOpponentsHand(scn.gameState(), scn.GetDSCard("monnok"), DS));
            assertEquals(id, id.equals("1105_18o"), query(scn).mayNotRemoveCardsFromOpponentsHand(scn.gameState(), scn.GetDSCard("monnok"), DS));
            assertTrue(id, query(scn).mayNotLookAtOpponentsHand(scn.gameState(), scn.GetDSCard("other"), DS));
        }
    }

    // ---- Vader's Bounty (V)

    @Test
    public void VadersBountyFirstSlipKeepsBobaAndVaderFromBeingForfeited() {
        for (String id : new String[]{"1106_48o", "1106_48"}) {
            var scn = scenario("L:luke=1_19", "D:bounty=" + id, "D:vader=1_168", "D:boba=5_91", "D:trooper=1_194");
            var site = scn.GetDSStartingLocation();
            var boba = scn.GetDSCard("boba");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), vader, boba, scn.GetDSCard("trooper"));
            assertTrue(query(scn).getDestiny(scn.gameState(), boba) < 3);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            var cause = scn.GetLSCard("luke");
            for (var card : new PhysicalCardImpl[]{boba, vader}) {
                assertFalse(id, query(scn).canBeTargetedBy(scn.gameState(), card, cause, Collections.singleton(TargetingReason.TO_BE_LOST)));
                assertEquals(id, id.endsWith("o"), query(scn).mayNotBeForfeitedInBattle(scn.gameState(), card));
            }
            assertFalse(query(scn).mayNotBeForfeitedInBattle(scn.gameState(), scn.GetDSCard("trooper")));
        }
    }

    // ---- Mercenary Armor (V)

    @Test
    public void MercenaryArmorFirstSlipLetsThePlayerChooseTheBonusForEachDraw() {
        for (String id : new String[]{"1107_7o", "1107_7"}) {
            for (boolean smuggler : new boolean[]{true, false}) {
                boolean first = id.endsWith("o");
                var scn = scenario("L:luke=1_19", "L:armor=" + id, "D:vader=1_168", "D:spy=1_190", "D:trooper=1_194");
                var site = scn.GetLSStartingLocation();
                var armor = scn.GetLSCard("armor");
                scn.StartGame();
                scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
                scn.AttachCardsTo(scn.GetLSCard("luke"), armor);
                if (smuggler) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy"));
                assertEquals(4, query(scn).getArmor(scn.gameState(), scn.GetLSCard("luke")), 0);
                toPhase(scn, LS, Phase.BATTLE, 3);
                scn.PrepareLSDestiny(3);
                scn.LSInitiateBattle(site);
                boolean[] offered = new boolean[1];
                stepUntil(scn, () -> {
                    offered[0] |= offered(scn, LS, armor, "Add 1 to destiny");
                    return offered[0] || scn.gameState().getBattleState() == null || scn.gameState().getBattleState().isReachedDamageSegment();
                });
                assertEquals(id + smuggler, first && smuggler, offered[0]);
                if (offered[0]) {
                    assertEquals(3, scn.gameState().getTopDrawDestinyState().getDrawDestinyEffect().getDestinyDrawValue(), 0);
                    scn.LSUseCardAction(armor, "Add 1 to destiny");
                }
                stepUntil(scn, () -> scn.gameState().getBattleState() == null || scn.gameState().getBattleState().isReachedDamageSegment());
                assertEquals(id + smuggler, smuggler ? 4 : 3, scn.gameState().getBattleState().getTotalBattleDestiny(scn.game(), LS), 0);
            }
        }
    }

    // ---- Bane Malar (V)

    @Test
    public void BaneMalarRevisedSlipProtectsForceDrainsOnlyWhileAtABattleground() {
        for (String id : new String[]{"1107_12o", "1107_12o2"}) {
            var scn = scenario("L:x=1_28", "D:bane=" + id, "D:hut=6_165", "D:cantina=1_290");
            var bane = scn.GetDSCard("bane");
            var hut = scn.GetDSCard("hut");
            var cantina = scn.GetDSCard("cantina");
            scn.StartGame();
            scn.MoveLocationToTable(hut);
            scn.MoveLocationToTable(cantina);
            for (var site : new PhysicalCardImpl[]{hut, cantina}) {
                scn.MoveCardsToLocation(site, bane);
                boolean battleground = Filters.battleground.accepts(scn.game(), site);
                assertEquals(site.getTitle(), site == cantina, battleground);
                assertEquals(id + " at " + site.getTitle(), battleground || id.equals("1107_12o"),
                        query(scn).cantCancelForceDrainAtLocation(scn.gameState(), cantina, scn.GetLSCard("x"), LS, DS));
            }
        }
    }

    // ---- Luke's Ultimatum

    @Test
    public void LukesUltimatumFirstTextAppliesByItselfInABattleAtAJabbasPalaceSite() {
        for (boolean palace : new boolean[]{true, false}) {
            var scn = scenario("L:ultimatum=1230_92o", "L:luke=1_19", "L:interrupt=1_106", "L:chamber=6_81", "D:trooper=1_194", "D:alter=1_242");
            var ultimatum = scn.GetLSCard("ultimatum");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("chamber"));
            var site = palace ? scn.GetLSCard("chamber") : scn.GetLSStartingLocation();
            scn.MoveCardsToLSSideOfTable(ultimatum);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
            toPhase(scn, LS, Phase.BATTLE, 3);
            assertFalse(offered(scn, LS, ultimatum, "Free us or die"));
            assertTrue(offered(scn, LS, ultimatum, "activate 2 Force"));
            assertFalse(query(scn).mayNotBeCanceled(scn.gameState(), scn.GetLSCard("interrupt")));
            scn.PrepareLSDestiny(3);
            scn.LSInitiateBattle(site);
            stepUntil(scn, scn::AwaitingLSWeaponsSegmentActions);
            assertEquals(palace, query(scn).mayNotBeCanceled(scn.gameState(), scn.GetLSCard("interrupt")));
            assertFalse(query(scn).mayNotBeCanceled(scn.gameState(), scn.GetDSCard("alter")));
            scn.PrepareLSDestiny(3);
            stepUntil(scn, () -> scn.gameState().getBattleState() == null || scn.gameState().getBattleState().isReachedDamageSegment());
            assertEquals(palace ? 4 : 3, scn.gameState().getBattleState().getTotalBattleDestiny(scn.game(), LS), 0);
        }
    }

    // ---- bare card: Death Star: Conference Room (V)

    @Test
    public void ConferenceRoomMakesTheLaserGateOfVirtualSetTwelveImmuneToSabotage() {
        for (String[] gate : new String[][]{{"1112_36", "yes"}, {"2_113", "no"}, {"1240_18", "no"}}) {
            var scn = scenario("L:x=1_28", "D:room=1116_53", "D:gate=" + gate[0]);
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("room"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gate"));
            assertEquals(gate[0], gate[1].equals("yes"), immune(scn, scn.GetDSCard("gate"), Title.Sabotage));
        }
    }
}
