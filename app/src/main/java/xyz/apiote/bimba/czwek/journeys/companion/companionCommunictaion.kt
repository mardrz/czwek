// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

package xyz.apiote.bimba.czwek.journeys.companion

import xyz.apiote.bimba.czwek.data.traffic.Step
import xyz.apiote.bimba.czwek.repo.Leg
import xyz.apiote.bimba.czwek.repo.Position

interface CompanionMessage

data class LegMessage(val leg: Leg, val currentStop: Int, val nextLeg: Leg?) : CompanionMessage

data class StepMessage(val step: Step, val nextStep: Step?, val nextLeg: Leg?, val index: Int) :
	CompanionMessage

class ExitMessage() : CompanionMessage

data class SnapPositionMessage(val position: Position?)