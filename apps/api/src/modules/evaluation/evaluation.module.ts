import { Module } from '@nestjs/common';
import { Be2Module } from '../be2.module';
import { CompanyModule } from '../company/company.module';
import { InterviewModule } from '../interview/interview.module';
import { NotificationModule } from '../notification/notification.module';
import { EvaluationsController } from './controllers/evaluations.controller';
import { EvaluationRepository } from './repositories/evaluation.repository';
import { EvaluationPolicy } from './policies/evaluation.policy';
import { EvaluationService } from './services/evaluation.service';

@Module({
  imports: [Be2Module, CompanyModule, InterviewModule, NotificationModule],
  controllers: [EvaluationsController],
  providers: [EvaluationRepository, EvaluationPolicy, EvaluationService],
})
export class EvaluationModule {}
